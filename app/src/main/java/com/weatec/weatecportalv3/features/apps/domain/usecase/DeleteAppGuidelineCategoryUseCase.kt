package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class DeleteAppGuidelineCategoryUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(id: Int): Result<String> {
        return repository.deleteGuidelineCategory(id)
    }
}