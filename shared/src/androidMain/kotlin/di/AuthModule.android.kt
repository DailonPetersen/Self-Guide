package com.selfguide.di

import android.content.Context
import org.koin.core.context.startKoin
import org.koin.android.ext.koin.androidContext

private var koinAppInstance: org.koin.core.KoinApplication? = null

actual fun initKoin(context: Any?) {
    koinAppInstance = startKoin {
        androidContext(context as android.content.Context)
        modules(platformModule, dataModule, domainModule, presentationModule)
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