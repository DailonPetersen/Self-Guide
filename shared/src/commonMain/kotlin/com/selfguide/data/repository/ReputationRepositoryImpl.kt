package com.selfguide.data.repository

import com.selfguide.data.remote.ReputationRemoteDataSource
import com.selfguide.domain.model.UserReputation
import com.selfguide.domain.repository.ReputationRepository

class ReputationRepositoryImpl(
    private val remoteDataSource: ReputationRemoteDataSource
) : ReputationRepository {
    override suspend fun getReputation(userId: String): Result<UserReputation?> = runCatching {
        remoteDataSource.fetchReputation(userId)
    }.recoverCatching { null }
}