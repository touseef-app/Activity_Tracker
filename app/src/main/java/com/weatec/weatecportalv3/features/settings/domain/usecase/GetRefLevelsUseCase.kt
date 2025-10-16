package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.RefLevel
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetRefLevelsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<RefLevel>> {
        return repository.getRefLevels()
    }
}