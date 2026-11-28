package com.selfguide.domain.repository

import kotlinx.coroutines.flow.Flow

interface AudioCacheManager {

    val cacheSizeMb: Flow<Double>

    suspend fun clearCache()
}
