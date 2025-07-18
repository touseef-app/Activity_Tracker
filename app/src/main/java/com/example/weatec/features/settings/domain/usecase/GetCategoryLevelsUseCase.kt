package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.apps.domain.repository.AppsRepository
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetCategoryLevelsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<RefCategoryLevel>> {
        return repository.getCategoryLevels()
    }
}