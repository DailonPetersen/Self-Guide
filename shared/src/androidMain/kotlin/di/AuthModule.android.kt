package com.selfguide.di

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.selfguide.audio.AudioPlayerService
import com.selfguide.geofence.GeofenceOrchestratorImpl
import com.selfguide.geofence.ConnectivityService
import com.selfguide.network.SupabaseProvider
import com.selfguide.network.SupabaseConfig
import com.selfguide.network.createSupabaseClient
import com.selfguide.notification.LocalNotificationService
import com.selfguide.security.SecureStorage
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.android.ext.koin.androidContext
import com.selfguide.audio.AppSettings
import com.selfguide.audio.AudioDownloadManager
import com.selfguide.database.LocalDatabase

private var koinAppInstance: org.koin.core.KoinApplication? = null

val platformAuthModule = module {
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
}

val platformAudioModule = module {
    factory { AudioPlayerService() }
    factory { AudioDownloadManager() }
}

actual fun initKoin(context: Any?) {
    koinAppInstance = startKoin {
        androidContext(context as android.content.Context)
        modules(platformAuthModule, platformAudioModule, dataModule, domainModule, presentationModule)
    }
}

fun getKoinApplication(): org.koin.core.KoinApplication {
    return koinAppInstance ?: throw IllegalStateException("Koin not initialized. Call initKoin() first.")
}

object AuthEventNotifier {
    private var googleSignInCallback: ((android.content.Intent?) -> Unit)? = null

    fun setGoogleSignInCallback(callback: (android.content.Intent?) -> Unit) {
        googleSignInCallback = callback
    }

    fun notifyGoogleSignInResult(data: android.content.Intent?) {
        googleSignInCallback?.invoke(data)
    }
}