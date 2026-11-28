package com.selfguide.di

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.selfguide.audio.AppSettings
import com.selfguide.audio.AudioDownloadManager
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
        val driver = NativeSqliteDriver(LocalDatabase.Schema, "selfguide.db")
        LocalDatabase(driver)
    }
    single { ConnectivityService() }
    single { AppSettings() }
    single { LocalNotificationService() }
    single { GeofenceOrchestratorImpl(get(), get(), get(), get(), get(), get()) }
    single { AudioDownloadManager() }
}
