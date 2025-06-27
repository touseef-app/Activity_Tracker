package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.UnacceptableIncidentSetting
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class UpdateUnacceptableIncidentSettingUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: UnacceptableIncidentSetting): Result<NoData> {
        return repository.updateUnacceptableIncidentSetting(params)
    }
}