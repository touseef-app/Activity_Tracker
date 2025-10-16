package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetCategoryTypesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<String>> {
        return repository.getCategoryTypes()
    }
}