package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.data.ContactType
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class UpdateContactTypeUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: ContactType): Result<NoData> {
        return repository.updateContactType(params)
    }
}