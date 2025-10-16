package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentReason
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository


class CreateScoreAdjustmentReasonUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: ScoreAdjustmentReason): Result<NoData> {
        return repository.createScoreAdjustmentReason(params)
    }
}