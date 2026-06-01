package com.streamvault

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class StreamVaultApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
