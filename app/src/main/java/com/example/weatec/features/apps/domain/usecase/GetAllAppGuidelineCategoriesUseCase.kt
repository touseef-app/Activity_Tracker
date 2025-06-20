package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.api.GetAppGuidelineCategoriesRequest
import com.example.weatec.features.apps.domain.repository.AppsRepository

class GetAllAppGuidelineCategoriesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<AppGuidelineCategory>> {
        return repository.getAllGuidelineCategories()
    }
}