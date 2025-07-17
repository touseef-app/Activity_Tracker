package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.ModuleSetting
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetSettingDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(id: Int): Result<ModuleSetting> {
        return repository.getSettingDetails(id)
    }
}