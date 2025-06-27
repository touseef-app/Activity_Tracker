package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.UnacceptableIncidentSetting
import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetUnacceptableIncidentSettingUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<UnacceptableIncidentSetting> {
        return repository.getUnacceptableIncidentSetting()
    }
}