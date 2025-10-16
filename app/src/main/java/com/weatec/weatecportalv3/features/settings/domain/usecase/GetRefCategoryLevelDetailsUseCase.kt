package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetRefCategoryLevelDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(level: String): Result<RefCategoryLevel> {
        return repository.getRefCategoryLevel(level)
    }
}