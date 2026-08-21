package com.moons.dream

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.moons.dream.data.AppContainer

class MoonsDreamApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannel(this)
        MobileAds.initialize(this)
    }
}
