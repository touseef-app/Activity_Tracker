package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetCategoryLevelsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<RefCategoryLevel>> {
        return repository.getCategoryLevels()
    }
}