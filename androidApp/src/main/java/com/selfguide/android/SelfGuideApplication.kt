package com.selfguide.android

import android.app.Application
import com.selfguide.data.local.AndroidPreferences
import com.selfguide.data.local.initAudioHelper
import com.selfguide.di.initKoin

// Runs for every process start, including those triggered by a receiver or service.
class SelfGuideApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidPreferences.init(this)
        initAudioHelper(this)
        initKoin(this)
    }
}
