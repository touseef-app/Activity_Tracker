package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.settings.data.ContactType
import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetContactTypeUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(type: String): Result<ContactType> {
        return repository.getContactType(type)
    }
}