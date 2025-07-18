package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class UpdateRefCategoryLevelDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: RefCategoryLevel): Result<NoData> {
        return repository.updateRefCategoryLevelDetails(params)
    }
}