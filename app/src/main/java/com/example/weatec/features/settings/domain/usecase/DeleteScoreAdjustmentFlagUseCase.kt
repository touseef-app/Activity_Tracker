package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class DeleteScoreAdjustmentFlagUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(flagId: Int): Result<NoData> {
        return repository.deleteScoreAdjustmentFlag(flagId)
    }
}