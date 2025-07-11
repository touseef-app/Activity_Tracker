package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.domain.repository.AppsRepository


class GetSameCategoryAppsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<List<App>> {
        return repository.getSameCategoryApps(appId)
    }
}