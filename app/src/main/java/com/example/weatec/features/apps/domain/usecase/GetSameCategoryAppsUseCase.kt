package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.api.CreateAppCategoryRequest
import com.example.weatec.features.apps.data.api.CreateAppGroupRequest
import com.example.weatec.features.apps.domain.repository.AppsRepository


class GetSameCategoryAppsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<List<App>> {
        return repository.getSameCategoryApps(appId)
    }
}