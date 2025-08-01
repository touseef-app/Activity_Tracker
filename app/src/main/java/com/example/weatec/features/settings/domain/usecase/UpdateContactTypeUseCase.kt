package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.ContactType
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class UpdateContactTypeUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: ContactType): Result<NoData> {
        return repository.updateContactType(params)
    }
}