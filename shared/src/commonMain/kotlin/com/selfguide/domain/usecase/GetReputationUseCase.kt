package com.selfguide.domain.usecase

import com.selfguide.domain.model.UserReputation
import com.selfguide.domain.repository.ReputationRepository

class GetReputationUseCase(
    private val repository: ReputationRepository
) {
    suspend operator fun invoke(userId: String): Result<UserReputation?> = repository.getReputation(userId)
}