package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.ContactType
import com.example.weatec.features.settings.data.HeaderLink
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class UpdateHeaderLinkUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: HeaderLink): Result<NoData> {
        return repository.updateHeaderLink(params)
    }
}