package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetRefCategoryLevelDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(level: String): Result<RefCategoryLevel> {
        return repository.getRefCategoryLevel(level)
    }
}