package com.example.activitytracker.domain.usecase

import com.example.activitytracker.domain.model.AppUsageSession
import com.example.activitytracker.domain.repository.UsageRepository
import kotlinx.coroutines.flow.Flow

class GetRecentUsageUseCase(
    private val usageRepository: UsageRepository
) {
    operator fun invoke(limit: Int = 20): Flow<List<AppUsageSession>> {
        return usageRepository.observeRecentSessions(limit)
    }
}
