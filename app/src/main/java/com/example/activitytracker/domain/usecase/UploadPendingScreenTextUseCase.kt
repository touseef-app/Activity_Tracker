package com.example.activitytracker.domain.usecase

import com.example.activitytracker.domain.repository.ScreenTextRepository
import com.example.activitytracker.domain.repository.ScreenTextUploadGateway

class UploadPendingScreenTextUseCase(
    private val screenTextRepository: ScreenTextRepository,
    private val uploadGateway: ScreenTextUploadGateway
) {
    suspend operator fun invoke(limit: Int = DEFAULT_LIMIT): Boolean {
        val pending = screenTextRepository.getPendingUpload(limit)
        if (pending.isEmpty) return true

        val uploaded = uploadGateway.upload(pending)
        if (!uploaded) return false

        screenTextRepository.markUploaded(pending.events.map { it.id })
        return true
    }

    private companion object {
        const val DEFAULT_LIMIT = 300
    }
}

