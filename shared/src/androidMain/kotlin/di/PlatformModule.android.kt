package com.selfguide.di

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.selfguide.audio.AppSettings
import com.selfguide.audio.AudioDownloadManager
import com.selfguide.audio.AudioPlayerService
import com.selfguide.data.local.SessionStorageImpl
import com.selfguide.data.remote.SupabaseConfig
import com.selfguide.data.remote.SupabaseProvider
import com.selfguide.data.remote.createSupabaseClient
import com.selfguide.database.LocalDatabase
import com.selfguide.domain.repository.SessionStorage
import com.selfguide.geofence.ConnectivityService
import com.selfguide.geofence.GeofenceOrchestratorImpl
import com.selfguide.notification.LocalNotificationService
import org.koin.dsl.module

val platformModule = module {
    single { createSupabaseClient() }
    single { SupabaseConfig() }
    single<SessionStorage> { SessionStorageImpl() }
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
