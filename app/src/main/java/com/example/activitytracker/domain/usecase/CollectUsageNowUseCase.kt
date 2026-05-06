package com.example.activitytracker.domain.usecase

import com.example.activitytracker.domain.model.UsageCollectionResult
import com.example.activitytracker.domain.repository.UsageRepository

class CollectUsageNowUseCase(
    private val usageRepository: UsageRepository
) {
    suspend operator fun invoke(
        windowStartMillis: Long,
        windowEndMillis: Long
    ): UsageCollectionResult = usageRepository.collectAndStoreUsage(windowStartMillis, windowEndMillis)
}
