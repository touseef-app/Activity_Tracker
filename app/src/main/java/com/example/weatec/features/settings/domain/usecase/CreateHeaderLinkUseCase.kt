package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.HeaderLink
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class CreateHeaderLinkUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: HeaderLink): Result<NoData> {
        return repository.createHeaderLink(params)
    }
}