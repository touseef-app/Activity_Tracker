package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.HeaderLink
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetHeaderLinksUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<HeaderLink>> {
        return repository.getHeaderLinks()
    }
}