package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.NewAppEmailSetting
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetNewAppEmailSettingUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(id: Int): Result<NewAppEmailSetting> {
        return repository.getNewAppEmailSetting(id)
    }
}