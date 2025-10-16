package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentReason
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetScoreAdjustmentReasonUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(reasonId: Int): Result<ScoreAdjustmentReason> {
        return repository.getScoreAdjustmentReason(reasonId)
    }
}