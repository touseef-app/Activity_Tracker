package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.data.ModuleSetting
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class UpdateRefLevelDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: RefLevel): Result<NoData> {
        return repository.updateRefLevelDetails(params)
    }
}