package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.api.GetAppGuidelineCategoriesRequest
import com.example.weatec.features.apps.domain.repository.AppsRepository

class GetAppGuidelineCategoriesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppGuidelineCategoriesRequest): Result<PaginationResponse<List<AppGuidelineCategory>>> {
        return repository.getGuidelineCategories(params)
    }
}