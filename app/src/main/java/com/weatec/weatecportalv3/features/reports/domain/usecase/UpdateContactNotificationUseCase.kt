package com.weatec.weatecportalv3.features.reports.domain.usecase

import com.weatec.weatecportalv3.features.reports.data.api.UpdateContactNotificationRequest
import com.weatec.weatecportalv3.features.reports.domain.repository.ReportsRepository

class UpdateContactNotificationUseCase(private val repository: ReportsRepository) {

    suspend operator fun invoke(request: UpdateContactNotificationRequest): Result<String> {
        return repository.updateContactNotification(request)
    }
}