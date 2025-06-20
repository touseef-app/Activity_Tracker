package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.domain.repository.AppsRepository

class GetCategoryTypesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<String>> {
        return repository.getCategoryTypes()
    }
}