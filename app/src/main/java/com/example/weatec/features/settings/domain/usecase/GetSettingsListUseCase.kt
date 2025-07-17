package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.settings.data.ModuleSetting
import com.example.weatec.features.settings.data.api.GetSettingsRequest
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class GetSettingsListUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: GetSettingsRequest): Result<PaginationResponse<List<ModuleSetting>>> {
        return repository.getSettingsList(params)
    }
}