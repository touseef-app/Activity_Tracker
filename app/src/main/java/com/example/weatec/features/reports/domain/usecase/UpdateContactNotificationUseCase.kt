package com.example.weatec.features.reports.domain.usecase

import com.example.weatec.features.reports.data.api.UpdateContactNotificationRequest
import com.example.weatec.features.reports.domain.repository.ReportsRepository

class UpdateContactNotificationUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: UpdateContactNotificationRequest): Result<String> {
        return repository.updateContactNotification(request)
    }
}