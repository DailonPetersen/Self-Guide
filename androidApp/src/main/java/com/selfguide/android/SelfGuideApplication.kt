package com.selfguide.android

import android.app.Application
import com.selfguide.data.local.AndroidPreferences
import com.selfguide.data.local.initAudioHelper
import com.selfguide.di.getKoinApplication
import com.selfguide.di.initKoin
import com.selfguide.domain.repository.GeofenceOrchestrator

// Runs for every process start, including those triggered by a receiver or service.
class SelfGuideApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidPreferences.init(this)
        initAudioHelper(this)
        initKoin(this)
        // Creating the orchestrator fills GeofenceOrchestratorHolder, read by GeofenceBroadcastReceiver.
        getKoinApplication().koin.get<GeofenceOrchestrator>()
    }
}
