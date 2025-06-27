package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.NewAppEmailSetting
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class UpdateNewAppEmailSettingUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: NewAppEmailSetting): Result<NoData> {
        return repository.updateNewAppEmailSetting(params)
    }
}