package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.UnacceptableIncidentSetting
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetUnacceptableIncidentSettingUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<UnacceptableIncidentSetting> {
        return repository.getUnacceptableIncidentSetting()
    }
}