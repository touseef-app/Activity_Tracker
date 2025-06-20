package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.domain.repository.AppsRepository

class GetCategoryLevelsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<AppCategoryLevel>> {
        return repository.getCategoryLevels()
    }
}