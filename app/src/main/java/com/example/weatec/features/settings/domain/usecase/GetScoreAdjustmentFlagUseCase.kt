package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.ScoreAdjustmentFlag
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetScoreAdjustmentFlagUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(flagId: Int): Result<ScoreAdjustmentFlag> {
        return repository.getScoreAdjustmentFlag(flagId)
    }
}