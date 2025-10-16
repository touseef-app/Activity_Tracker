package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.ContactType
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetContactTypeUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(type: String): Result<ContactType> {
        return repository.getContactType(type)
    }
}