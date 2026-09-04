package com.moons.dream

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.moons.dream.data.AppContainer
import com.moons.dream.push.FcmNotificationHelper
import com.moons.dream.push.FcmTopicManager

class MoonsDreamApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannel(this)
        FcmNotificationHelper.ensureChannel(this)
        FcmTopicManager.subscribeDailyTopic()
        FcmTopicManager.refreshTokenLog()
        MobileAds.initialize(this)
    }
}
