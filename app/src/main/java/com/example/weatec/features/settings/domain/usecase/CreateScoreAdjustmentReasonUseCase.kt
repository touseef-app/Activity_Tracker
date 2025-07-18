package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class CreateScoreAdjustmentReasonUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: ScoreAdjustmentReason): Result<NoData> {
        return repository.createScoreAdjustmentReason(params)
    }
}