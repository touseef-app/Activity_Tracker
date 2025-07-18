package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetScoreAdjustmentReasonUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(reasonId: Int): Result<ScoreAdjustmentReason> {
        return repository.getScoreAdjustmentReason(reasonId)
    }
}