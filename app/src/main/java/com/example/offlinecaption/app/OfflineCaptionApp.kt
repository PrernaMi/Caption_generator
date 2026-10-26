package com.example.offlinecaption.app

import android.app.Application
import com.example.offlinecaption.core.common.AppContainer
import com.example.offlinecaption.core.common.DefaultAppContainer

class OfflineCaptionApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
