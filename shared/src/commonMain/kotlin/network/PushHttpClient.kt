package com.selfguide.network

import io.ktor.client.HttpClient

expect fun createPushHttpClient(): HttpClient
