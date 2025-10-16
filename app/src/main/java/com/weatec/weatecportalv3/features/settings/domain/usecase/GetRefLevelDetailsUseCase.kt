package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.RefLevel
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetRefLevelDetailsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(level: String): Result<RefLevel> {
        return repository.getRefLevel(level)
    }
}