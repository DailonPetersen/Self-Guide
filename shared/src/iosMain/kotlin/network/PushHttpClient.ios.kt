package com.selfguide.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

actual fun createPushHttpClient(): HttpClient = HttpClient(Darwin)
