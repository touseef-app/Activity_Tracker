package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.apps.data.api.CreateAppCategoryRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class CreateAppCategoryUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: CreateAppCategoryRequest): Result<NoData> {
        return repository.createAppCategory(params)
    }
}