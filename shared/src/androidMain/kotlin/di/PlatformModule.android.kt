package com.selfguide.di

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.selfguide.data.local.AppSettingsStoreImpl
import com.selfguide.data.local.AudioDownloadManagerImpl
import com.selfguide.data.local.AudioPlayerServiceImpl
import com.selfguide.data.local.ConnectivityService
import com.selfguide.data.local.GeofenceOrchestratorImpl
import com.selfguide.data.local.LocalNotifierImpl
import com.selfguide.data.local.LocationProviderImpl
import com.selfguide.data.local.PushTokenStorageImpl
import com.selfguide.data.local.SessionStorageImpl
import com.selfguide.data.local.UserTierCacheImpl
import com.selfguide.data.remote.BillingServiceImpl
import com.selfguide.data.remote.SupabaseConfig
import com.selfguide.data.remote.SupabaseProvider
import com.selfguide.data.remote.createSupabaseClient
import com.selfguide.database.LocalDatabase
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.AudioCacheManager
import com.selfguide.domain.repository.AudioDownloader
import com.selfguide.domain.repository.AudioPlayerService
import com.selfguide.domain.repository.BillingService
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.repository.LocalNotifier
import com.selfguide.domain.repository.LocationProvider
import com.selfguide.domain.repository.PushTokenStorage
import com.selfguide.domain.repository.SessionStorage
import com.selfguide.domain.repository.UserTierCache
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
    single<LocalNotifier> { LocalNotifierImpl(get()) }
    single<PushTokenStorage> { PushTokenStorageImpl() }
    single<BillingService> { BillingServiceImpl(get()) }
    single<UserTierCache> { UserTierCacheImpl() }
    single<LocationProvider> { LocationProviderImpl(get()) }
    single { GeofenceOrchestratorImpl(get(), get(), get(), get(), get(), get(), get()) }
    single<GeofenceOrchestrator> { get<GeofenceOrchestratorImpl>() }
    factory<AudioPlayerService> { AudioPlayerServiceImpl() }
    single { AudioDownloadManagerImpl() }
    single<AudioDownloader> { get<AudioDownloadManagerImpl>() }
    single<AudioCacheManager> { get<AudioDownloadManagerImpl>() }
}
