package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.data.UnacceptableIncidentSetting
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class UpdateUnacceptableIncidentSettingUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: UnacceptableIncidentSetting): Result<NoData> {
        return repository.updateUnacceptableIncidentSetting(params)
    }
}