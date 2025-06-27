package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.domain.repository.AppsRepository


class GetUserAssignedAppDetailsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<App> {
        return repository.getUserAssignedAppDetails(appId)
    }
}