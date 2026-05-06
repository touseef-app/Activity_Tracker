package com.example.activitytracker.domain.usecase

import com.example.activitytracker.domain.repository.UploadGateway
import com.example.activitytracker.domain.repository.UsageRepository

class UploadPendingUsageUseCase(
    private val usageRepository: UsageRepository,
    private val uploadGateway: UploadGateway
) {
    suspend operator fun invoke(limit: Int = DEFAULT_LIMIT): Boolean {
        val pending = usageRepository.getPendingUpload(limit)
        if (pending.isEmpty) return true

        val uploaded = uploadGateway.upload(pending)
        if (!uploaded) return false

        usageRepository.markUploaded(
            sessionIds = pending.sessions.map { it.id },
            dailyIds = pending.dailyAggregates.map { it.id }
        )
        return true
    }

    private companion object {
        const val DEFAULT_LIMIT = 200
    }
}
