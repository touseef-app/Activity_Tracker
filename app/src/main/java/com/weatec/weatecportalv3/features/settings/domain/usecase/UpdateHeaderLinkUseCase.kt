package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.data.HeaderLink
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class UpdateHeaderLinkUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: HeaderLink): Result<NoData> {
        return repository.updateHeaderLink(params)
    }
}