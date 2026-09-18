package com.moons.dream

import android.app.Application
import com.moons.dream.ads.InterstitialAdManager
import com.moons.dream.data.AppContainer
import com.moons.dream.push.FcmNotificationHelper
import com.moons.dream.push.FcmTopicManager

class MoonsDreamApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        InterstitialAdManager.initializeSdks(this)
        NotificationHelper.ensureChannel(this)
        FcmNotificationHelper.ensureChannel(this)
        FcmTopicManager.subscribeDailyTopic()
        FcmTopicManager.refreshTokenLog()
    }
}
