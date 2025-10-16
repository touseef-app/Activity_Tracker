package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.data.ModuleSetting
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class UpdateSettingDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: ModuleSetting): Result<NoData> {
        return repository.updateSettingDetails(params)
    }
}