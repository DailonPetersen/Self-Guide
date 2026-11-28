package com.selfguide.di

import com.selfguide.audio.AppSettings
import com.selfguide.audio.AudioDownloadManager
import com.selfguide.geofence.GeofenceOrchestratorImpl
import com.selfguide.geofence.ConnectivityService
import com.selfguide.network.SupabaseProvider
import com.selfguide.network.SupabaseConfig
import com.selfguide.network.createSupabaseClient
import com.selfguide.notification.LocalNotificationService
import com.selfguide.security.SecureStorage
import org.koin.core.context.startKoin
import org.koin.dsl.module
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.selfguide.database.LocalDatabase

val platformModule = module {
    single { createSupabaseClient() }
    single { SupabaseConfig() }
    single { SecureStorage() }
    single { SupabaseProvider(get(), get()) }
    single {
        val driver = NativeSqliteDriver(LocalDatabase.Schema, "selfguide.db")
        LocalDatabase(driver)
    }
    single { ConnectivityService() }
    single { AppSettings() }
    single { LocalNotificationService() }
    single { GeofenceOrchestratorImpl(get(), get(), get(), get(), get(), get()) }
}

val platformAudioModule = module {
    single { AudioDownloadManager() }
}

@ObjCName("InitKoin")
fun initKoin(context: Any?) {
    startKoin {
        modules(platformModule, platformAudioModule, dataModule, domainModule, presentationModule)
    }
}