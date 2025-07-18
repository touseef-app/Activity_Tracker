package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.data.ModuleSetting
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetRefLevelDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(level: String): Result<RefLevel> {
        return repository.getRefLevel(level)
    }
}