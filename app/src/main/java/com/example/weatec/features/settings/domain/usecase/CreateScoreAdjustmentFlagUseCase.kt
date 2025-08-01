package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.data.ScoreAdjustmentFlag
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class CreateScoreAdjustmentFlagUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: ScoreAdjustmentFlag): Result<NoData> {
        return repository.createScoreAdjustmentFlag(params)
    }
}