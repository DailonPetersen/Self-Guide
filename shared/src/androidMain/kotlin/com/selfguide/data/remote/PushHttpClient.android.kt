package com.selfguide.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android

actual fun createPushHttpClient(): HttpClient = HttpClient(Android)
