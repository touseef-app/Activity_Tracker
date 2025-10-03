package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.domain.repository.AppsRepository


class DeleteAppGuidelineCategoryUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(id: Int): Result<String> {
        return repository.deleteGuidelineCategory(id)
    }
}