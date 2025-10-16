package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.data.RefLevel
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class UpdateRefLevelDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: RefLevel): Result<NoData> {
        return repository.updateRefLevelDetails(params)
    }
}