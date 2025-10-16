package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetTypesUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<String>> {
        return repository.getTypes()
    }
}