package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetTypesUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<String>> {
        return repository.getTypes()
    }
}