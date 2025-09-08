package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.domain.repository.SettingsRepository


class DeleteHeaderLinkUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(id: Int): Result<String> {
        return repository.deleteHeaderLink(id)
    }
}