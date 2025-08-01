package com.example.weatec.features.settings.domain.usecase

import android.R.attr.type
import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.settings.data.ContactType
import com.example.weatec.features.settings.data.HeaderLink
import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetHeaderLinkUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(id: Int): Result<HeaderLink> {
        return repository.getHeaderLink(id)
    }
}