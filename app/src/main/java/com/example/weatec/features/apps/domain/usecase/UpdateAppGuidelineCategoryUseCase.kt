package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.domain.repository.AppsRepository


class UpdateAppGuidelineCategoryUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(body: AppGuidelineCategory): Result<String> {
        return repository.updateGuidelineCategory(body)
    }
}