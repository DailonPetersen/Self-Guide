package com.selfguide.data.remote

import com.selfguide.domain.model.UserReputation

interface ReputationRemoteDataSource {
    suspend fun fetchReputation(userId: String): UserReputation?
}