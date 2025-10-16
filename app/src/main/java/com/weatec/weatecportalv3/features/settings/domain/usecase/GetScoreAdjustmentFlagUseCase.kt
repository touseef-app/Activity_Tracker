package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentFlag
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetScoreAdjustmentFlagUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(flagId: Int): Result<ScoreAdjustmentFlag> {
        return repository.getScoreAdjustmentFlag(flagId)
    }
}