package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.settings.data.ContactType
import com.example.weatec.features.settings.data.HeaderLink
import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetHeaderLinksUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<HeaderLink>> {
        return repository.getHeaderLinks()
    }
}