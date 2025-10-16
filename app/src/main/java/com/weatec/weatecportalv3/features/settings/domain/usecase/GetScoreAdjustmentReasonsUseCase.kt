package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentReason
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository


class GetScoreAdjustmentReasonsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<ScoreAdjustmentReason>> {
        return repository.getScoreAdjustmentReasons()
    }
}