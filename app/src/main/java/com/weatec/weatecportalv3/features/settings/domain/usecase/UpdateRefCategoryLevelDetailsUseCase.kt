package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class UpdateRefCategoryLevelDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: RefCategoryLevel): Result<NoData> {
        return repository.updateRefCategoryLevelDetails(params)
    }
}