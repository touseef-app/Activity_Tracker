package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.apps.data.api.CreateAppCategoryRequest
import com.example.weatec.features.apps.data.api.CreateAppGroupRequest
import com.example.weatec.features.apps.domain.repository.AppsRepository


class CreateAppCategoryUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: CreateAppCategoryRequest): Result<NoData> {
        return repository.createAppCategory(params)
    }
}