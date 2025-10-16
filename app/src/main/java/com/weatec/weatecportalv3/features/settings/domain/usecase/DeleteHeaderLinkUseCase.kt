package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository


class DeleteHeaderLinkUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(id: Int): Result<String> {
        return repository.deleteHeaderLink(id)
    }
}