package com.moons.dream.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.moons.dream.BuildConfig

/**
 * 사용자 액션 시 전면 광고.
 * - Debug: Google 테스트 유닛 ID (쿨다운 없음)
 * - Release: 실 유닛 ID + 240초 쿨다운
 * 광고 미준비/실패/쿨다운이면 즉시 [onContinue] 실행.
 */
class InterstitialAdManager(
    private val activity: Activity,
) {
    private val prefs = activity.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var interstitialAd: InterstitialAd? = null
    private var loading = false
    private var pendingAction: (() -> Unit)? = null

    fun preload() {
        if (activity.isFinishing || activity.isDestroyed) return
        if (loading || interstitialAd != null) return

        loading = true
        InterstitialAd.load(
            activity,
            BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loading = false
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading = false
                    interstitialAd = null
                }
            },
        )
    }

    fun showThenContinue(onContinue: () -> Unit) {
        if (!canShow()) {
            onContinue()
            preload()
            return
        }

        val ad = interstitialAd
        if (ad == null) {
            onContinue()
            preload()
            return
        }

        interstitialAd = null
        pendingAction = onContinue
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                recordShown()
            }

            override fun onAdDismissedFullScreenContent() {
                finishPendingAction()
                preload()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                finishPendingAction()
                preload()
            }
        }
        ad.show(activity)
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
        private const val PREFS_NAME = "moons_dream_ads"
        private const val KEY_LAST_SHOWN_AT = "last_interstitial_shown_at"
        private const val COOLDOWN_MS = 240_000L
    }
}
