package com.moons.dream

import android.app.Application
import com.moons.dream.data.AppContainer

class MoonsDreamApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
