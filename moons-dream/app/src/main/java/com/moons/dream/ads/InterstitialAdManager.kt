package com.moons.dream.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.bytedance.sdk.openadsdk.api.init.PAGConfig
import com.bytedance.sdk.openadsdk.api.init.PAGSdk
import com.bytedance.sdk.openadsdk.api.interstitial.PAGInterstitialAd
import com.bytedance.sdk.openadsdk.api.interstitial.PAGInterstitialAdInteractionListener
import com.bytedance.sdk.openadsdk.api.interstitial.PAGInterstitialAdLoadListener
import com.bytedance.sdk.openadsdk.api.interstitial.PAGInterstitialRequest
import com.fsn.cauly.CaulyAdInfoBuilder
import com.fsn.cauly.CaulyInterstitialAd
import com.fsn.cauly.CaulyInterstitialAdListener
import com.fsn.cauly.Logger
import com.moons.dream.BuildConfig
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds

/**
 * 카울리 → 팽글 → 유니티 전면 워터폴.
 * 화면은 기다리지 않고 바로 진행하고, 광고는 뒤에서 순차 요청한다.
 * Debug는 쿨다운 없음. Release는 240초.
 */
class InterstitialAdManager(
    private val activity: Activity,
) : CaulyInterstitialAdListener {
    private val prefs = activity.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var caulyAd: CaulyInterstitialAd? = null
    private var pangleAd: PAGInterstitialAd? = null
    private var loading = false
    private var network = NETWORK_IDLE

    fun initialize() {
        if (BuildConfig.DEBUG) {
            Logger.setLogLevel(Logger.LogLevel.Info)
        }
        initializeSdks(activity)
        Log.i(
            TAG,
            "ads ready cauly=${BuildConfig.CAULY_APP_CODE} " +
                "pangle=${BuildConfig.PANGLE_APP_ID}/${BuildConfig.PANGLE_INTERSTITIAL_SLOT_ID} " +
                "unity=${BuildConfig.UNITY_GAME_ID}/${BuildConfig.UNITY_INTERSTITIAL_PLACEMENT_ID}",
        )
    }

    fun showThenContinue(onContinue: () -> Unit) {
        onContinue()
        startWaterfall()
    }

    private fun startWaterfall() {
        if (!canShow()) {
            Log.i(TAG, "skip cooldown")
            return
        }
        if (activity.isFinishing || activity.isDestroyed) {
            return
        }
        if (loading) {
            Log.i(TAG, "request already in flight")
            return
        }

        loading = true
        network = NETWORK_CAULY
        Log.i(TAG, "request cauly slot=${BuildConfig.CAULY_APP_CODE}")
        try {
            val ad = CaulyInterstitialAd()
            ad.setAdInfo(CaulyAdInfoBuilder(BuildConfig.CAULY_APP_CODE).build())
            ad.setInterstialAdListener(this)
            caulyAd = ad
            ad.requestInterstitialAd(activity)
        } catch (error: Exception) {
            Log.w(TAG, "cauly request failed", error)
            loadPangle("cauly request exception")
        }
    }

    override fun onReceiveInterstitialAd(ad: CaulyInterstitialAd, isChargeableAd: Boolean) {
        onMain {
            if (network != NETWORK_CAULY) return@onMain
            Log.i(TAG, "cauly received chargeable=$isChargeableAd")
            if (activity.isFinishing || activity.isDestroyed) {
                ad.cancel()
                finishWaterfall("activity gone")
                return@onMain
            }
            try {
                ad.show()
                network = NETWORK_DONE
                recordShown()
                Log.i(TAG, "cauly shown")
            } catch (error: Exception) {
                Log.w(TAG, "cauly show failed", error)
                loadPangle("cauly show failed")
            }
        }
    }

    override fun onFailedToReceiveInterstitialAd(
        ad: CaulyInterstitialAd,
        errorCode: Int,
        errorMsg: String,
    ) {
        onMain {
            caulyAd = null
            loadPangle("cauly fail $errorCode $errorMsg")
        }
    }

    override fun onClosedInterstitialAd(ad: CaulyInterstitialAd) {
        onMain {
            Log.i(TAG, "cauly closed")
            caulyAd = null
            finishWaterfall("cauly closed")
        }
    }

    override fun onLeaveInterstitialAd(ad: CaulyInterstitialAd) {
        Log.i(TAG, "cauly left app")
    }

    override fun onClickInterstitialAd(ad: CaulyInterstitialAd) {
        Log.i(TAG, "cauly clicked")
    }

    override fun onTimeout(ad: CaulyInterstitialAd, errorMsg: String) {
        onMain {
            caulyAd = null
            loadPangle("cauly timeout $errorMsg")
        }
    }

    private fun loadPangle(reason: String) {
        onMain {
            if (network != NETWORK_CAULY) return@onMain
            network = NETWORK_PANGLE
            Log.i(TAG, "advance pangle: $reason")
            if (activity.isFinishing || activity.isDestroyed) {
                finishWaterfall("activity gone")
                return@onMain
            }
            if (!PAGSdk.isInitSuccess()) {
                loadUnity("pangle not initialized")
                return@onMain
            }
            PAGInterstitialAd.loadAd(
                BuildConfig.PANGLE_INTERSTITIAL_SLOT_ID,
                PAGInterstitialRequest(),
                object : PAGInterstitialAdLoadListener {
                    override fun onError(code: Int, message: String) {
                        loadUnity("pangle fail $code $message")
                    }

                    override fun onAdLoaded(ad: PAGInterstitialAd) {
                        onMain {
                            if (network != NETWORK_PANGLE) return@onMain
                            if (activity.isFinishing || activity.isDestroyed) {
                                finishWaterfall("activity gone")
                                return@onMain
                            }
                            pangleAd = ad
                            ad.setAdInteractionListener(pangleInteractionListener)
                            try {
                                ad.show(activity)
                                network = NETWORK_DONE
                                recordShown()
                                Log.i(TAG, "pangle shown")
                            } catch (error: Exception) {
                                Log.w(TAG, "pangle show failed", error)
                                loadUnity("pangle show failed")
                            }
                        }
                    }
                },
            )
        }
    }

    private val pangleInteractionListener = object : PAGInterstitialAdInteractionListener {
        override fun onAdShowed() {
            Log.i(TAG, "pangle ad showed")
        }

        override fun onAdClicked() {
            Log.i(TAG, "pangle clicked")
        }

        override fun onAdDismissed() {
            onMain {
                Log.i(TAG, "pangle closed")
                pangleAd = null
                finishWaterfall("pangle closed")
            }
        }
    }

    private fun loadUnity(reason: String) {
        onMain {
            if (network != NETWORK_PANGLE) return@onMain
            network = NETWORK_UNITY
            Log.i(TAG, "advance unity: $reason")
            if (activity.isFinishing || activity.isDestroyed) {
                finishWaterfall("activity gone")
                return@onMain
            }
            if (!UnityAds.isInitialized) {
                finishWaterfall("unity not initialized")
                return@onMain
            }
            UnityAds.load(
                BuildConfig.UNITY_INTERSTITIAL_PLACEMENT_ID,
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        onMain {
                            if (network != NETWORK_UNITY) return@onMain
                            if (activity.isFinishing || activity.isDestroyed) {
                                finishWaterfall("activity gone")
                                return@onMain
                            }
                            network = NETWORK_DONE
                            UnityAds.show(activity, placementId, unityShowListener)
                        }
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String,
                    ) {
                        finishWaterfall("unity fail $error $message")
                    }
                },
            )
        }
    }

    private val unityShowListener = object : IUnityAdsShowListener {
        override fun onUnityAdsShowFailure(
            placementId: String,
            error: UnityAds.UnityAdsShowError,
            message: String,
        ) {
            onMain {
                Log.w(TAG, "unity show failed $error $message")
                finishWaterfall("unity show failed")
            }
        }

        override fun onUnityAdsShowStart(placementId: String) {
            recordShown()
            Log.i(TAG, "unity shown")
        }

        override fun onUnityAdsShowClick(placementId: String) {
            Log.i(TAG, "unity clicked")
        }

        override fun onUnityAdsShowComplete(
            placementId: String,
            state: UnityAds.UnityAdsShowCompletionState,
        ) {
            onMain {
                Log.i(TAG, "unity closed $state")
                finishWaterfall("unity closed")
            }
        }
    }

    private fun finishWaterfall(reason: String) {
        onMain {
            if (!loading && network == NETWORK_IDLE) return@onMain
            Log.i(TAG, "waterfall end: $reason")
            loading = false
            network = NETWORK_IDLE
            caulyAd = null
            pangleAd = null
        }
    }

    private fun canShow(): Boolean {
        if (BuildConfig.DEBUG) return true
        val lastShownAt = prefs.getLong(KEY_LAST_SHOWN_AT, 0L)
        if (lastShownAt <= 0L) return true
        val elapsed = System.currentTimeMillis() - lastShownAt
        return elapsed >= COOLDOWN_MS
    }

    private fun recordShown() {
        prefs.edit()
            .putLong(KEY_LAST_SHOWN_AT, System.currentTimeMillis())
            .apply()
    }

    private fun onMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    companion object {
        private const val TAG = "DreamAds"
        private const val PREFS_NAME = "moons_dream_ads"
        private const val KEY_LAST_SHOWN_AT = "last_interstitial_shown_at"
        private const val COOLDOWN_MS = 240_000L
        private const val NETWORK_IDLE = 0
        private const val NETWORK_CAULY = 1
        private const val NETWORK_PANGLE = 2
        private const val NETWORK_UNITY = 3
        private const val NETWORK_DONE = 4

        @Volatile
        private var sdksStarted = false

        fun initializeSdks(context: Context) {
            if (sdksStarted) return
            synchronized(this) {
                if (sdksStarted) return
                sdksStarted = true
            }
            val appContext = context.applicationContext
            initPangle(appContext)
            initUnity(appContext)
        }

        private fun initPangle(appContext: Context) {
            if (PAGSdk.isInitSuccess()) return
            val config = PAGConfig.Builder()
                .appId(BuildConfig.PANGLE_APP_ID)
                .debugLog(BuildConfig.DEBUG)
                .build()
            PAGSdk.init(
                appContext,
                config,
                object : PAGSdk.PAGInitCallback {
                    override fun success() {
                        Log.i(TAG, "pangle init success")
                    }

                    override fun fail(code: Int, msg: String) {
                        Log.w(TAG, "pangle init fail $code $msg")
                    }
                },
            )
        }

        private fun initUnity(appContext: Context) {
            if (UnityAds.isInitialized) return
            UnityAds.initialize(
                appContext,
                BuildConfig.UNITY_GAME_ID,
                BuildConfig.DEBUG,
                object : IUnityAdsInitializationListener {
                    override fun onInitializationComplete() {
                        Log.i(TAG, "unity init success")
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError,
                        message: String,
                    ) {
                        Log.w(TAG, "unity init fail $error $message")
                    }
                },
            )
        }
    }
}
