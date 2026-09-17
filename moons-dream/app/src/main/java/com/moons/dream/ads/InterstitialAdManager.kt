package com.moons.dream.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.fsn.cauly.CaulyAdInfoBuilder
import com.fsn.cauly.CaulyInterstitialAd
import com.fsn.cauly.CaulyInterstitialAdListener
import com.fsn.cauly.Logger
import com.moons.dream.BuildConfig

/**
 * 사용자 액션 시 카울리 전면.
 * 버튼에서 요청하고, [onReceiveInterstitialAd]에서 바로 show 한다.
 * 실패/타임아웃/쿨다운이면 원래 가려던 화면으로 이동.
 * Debug는 쿨다운 없음. Release는 240초.
 */
class InterstitialAdManager(
    private val activity: Activity,
) : CaulyInterstitialAdListener {
    private val prefs = activity.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var interstitialAd: CaulyInterstitialAd? = null
    private var loading = false
    private var pendingAction: (() -> Unit)? = null

    fun initialize() {
        if (BuildConfig.DEBUG) {
            Logger.setLogLevel(Logger.LogLevel.Info)
        }
        Log.i(TAG, "ads ready appCode=${BuildConfig.CAULY_APP_CODE}")
    }

    fun showThenContinue(onContinue: () -> Unit) {
        if (!canShow()) {
            onContinue()
            return
        }
        if (activity.isFinishing || activity.isDestroyed) {
            onContinue()
            return
        }
        if (loading) {
            Log.i(TAG, "request already in flight")
            return
        }

        pendingAction = onContinue
        loading = true
        try {
            val ad = CaulyInterstitialAd()
            ad.setAdInfo(CaulyAdInfoBuilder(BuildConfig.CAULY_APP_CODE).build())
            ad.setInterstialAdListener(this)
            interstitialAd = ad
            Log.i(TAG, "request interstitial appCode=${BuildConfig.CAULY_APP_CODE}")
            ad.requestInterstitialAd(activity)
        } catch (error: Exception) {
            loading = false
            interstitialAd = null
            Log.w(TAG, "request failed", error)
            finishPendingAction()
        }
    }

    override fun onReceiveInterstitialAd(ad: CaulyInterstitialAd, isChargeableAd: Boolean) {
        loading = false
        Log.i(TAG, "interstitial received chargeable=$isChargeableAd")
        if (pendingAction == null || activity.isFinishing || activity.isDestroyed) {
            ad.cancel()
            interstitialAd = null
            finishPendingAction()
            return
        }
        try {
            ad.show()
            recordShown()
            Log.i(TAG, "interstitial shown")
        } catch (error: Exception) {
            Log.w(TAG, "show failed", error)
            interstitialAd = null
            finishPendingAction()
        }
    }

    override fun onFailedToReceiveInterstitialAd(
        ad: CaulyInterstitialAd,
        errorCode: Int,
        errorMsg: String,
    ) {
        loading = false
        interstitialAd = null
        Log.w(TAG, "load failed: $errorCode $errorMsg")
        finishPendingAction()
    }

    override fun onClosedInterstitialAd(ad: CaulyInterstitialAd) {
        Log.i(TAG, "interstitial closed")
        interstitialAd = null
        finishPendingAction()
    }

    override fun onLeaveInterstitialAd(ad: CaulyInterstitialAd) {
        Log.i(TAG, "interstitial left app")
    }

    override fun onClickInterstitialAd(ad: CaulyInterstitialAd) {
        Log.i(TAG, "interstitial clicked")
    }

    override fun onTimeout(ad: CaulyInterstitialAd, errorMsg: String) {
        loading = false
        interstitialAd = null
        Log.w(TAG, "interstitial timeout: $errorMsg")
        finishPendingAction()
    }

    private fun finishPendingAction() {
        pendingAction?.invoke()
        pendingAction = null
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

    companion object {
        private const val TAG = "DreamAds"
        private const val PREFS_NAME = "moons_dream_ads"
        private const val KEY_LAST_SHOWN_AT = "last_interstitial_shown_at"
        private const val COOLDOWN_MS = 240_000L
    }
}
