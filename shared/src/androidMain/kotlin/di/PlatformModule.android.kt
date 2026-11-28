package com.selfguide.di

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.selfguide.data.local.AppSettingsStoreImpl
import com.selfguide.data.local.AudioDownloadManagerImpl
import com.selfguide.data.local.AudioPlayerServiceImpl
import com.selfguide.data.local.SessionStorageImpl
import com.selfguide.data.remote.SupabaseConfig
import com.selfguide.data.remote.SupabaseProvider
import com.selfguide.data.remote.createSupabaseClient
import com.selfguide.database.LocalDatabase
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.AudioCacheManager
import com.selfguide.domain.repository.AudioDownloader
import com.selfguide.domain.repository.AudioPlayerService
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
    single<AppSettingsStore> { AppSettingsStoreImpl() }
    single { LocalNotificationService(get()) }
    single { GeofenceOrchestratorImpl(get(), get(), get(), get(), get(), get(), get()) }
    factory<AudioPlayerService> { AudioPlayerServiceImpl() }
    single { AudioDownloadManagerImpl() }
    single<AudioDownloader> { get<AudioDownloadManagerImpl>() }
    single<AudioCacheManager> { get<AudioDownloadManagerImpl>() }
}
