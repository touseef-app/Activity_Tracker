package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.ModuleSetting
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetSettingDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(id: Int): Result<ModuleSetting> {
        return repository.getSettingDetails(id)
    }
}