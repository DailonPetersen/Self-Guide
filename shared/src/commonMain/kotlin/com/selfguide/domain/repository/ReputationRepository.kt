package com.selfguide.domain.repository

import com.selfguide.domain.model.UserReputation

interface ReputationRepository {
    suspend fun getReputation(userId: String): Result<UserReputation?>
}