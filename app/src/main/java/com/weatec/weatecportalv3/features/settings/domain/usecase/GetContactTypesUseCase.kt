package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.ContactType
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetContactTypesUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<ContactType>> {
        return repository.getContactTypes()
    }
}