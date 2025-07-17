package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.ModuleSetting
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class UpdateSettingDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: ModuleSetting): Result<NoData> {
        return repository.updateSettingDetails(params)
    }
}