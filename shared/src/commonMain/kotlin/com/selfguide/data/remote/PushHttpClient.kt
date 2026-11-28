package com.selfguide.data.remote

import io.ktor.client.HttpClient

expect fun createPushHttpClient(): HttpClient
