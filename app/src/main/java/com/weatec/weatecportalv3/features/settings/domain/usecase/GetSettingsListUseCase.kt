package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.settings.data.ModuleSetting
import com.weatec.weatecportalv3.features.settings.data.api.GetSettingsRequest
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository


class GetSettingsListUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: GetSettingsRequest): Result<PaginationResponse<List<ModuleSetting>>> {
        return repository.getSettingsList(params)
    }
}