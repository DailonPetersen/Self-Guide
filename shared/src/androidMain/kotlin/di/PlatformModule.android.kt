package com.selfguide.di

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.selfguide.audio.AppSettings
import com.selfguide.audio.AudioDownloadManager
import com.selfguide.audio.AudioPlayerService
import com.selfguide.database.LocalDatabase
import com.selfguide.geofence.ConnectivityService
import com.selfguide.geofence.GeofenceOrchestratorImpl
import com.selfguide.network.SupabaseConfig
import com.selfguide.network.SupabaseProvider
import com.selfguide.network.createSupabaseClient
import com.selfguide.notification.LocalNotificationService
import com.selfguide.security.SecureStorage
import org.koin.dsl.module

val platformModule = module {
    single { createSupabaseClient() }
    single { SupabaseConfig() }
    single { SecureStorage() }
    single { SupabaseProvider(get(), get()) }
    single {
        val driver = AndroidSqliteDriver(LocalDatabase.Schema, get(), "selfguide.db")
        LocalDatabase(driver)
    }
    single { ConnectivityService(get()) }
    single { AppSettings() }
    single { LocalNotificationService(get()) }
    single { GeofenceOrchestratorImpl(get(), get(), get(), get(), get(), get(), get()) }
    factory { AudioPlayerService() }
    factory { AudioDownloadManager() }
}
