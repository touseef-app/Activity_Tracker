package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentFlag
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository


class CreateScoreAdjustmentFlagUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(params: ScoreAdjustmentFlag): Result<NoData> {
        return repository.createScoreAdjustmentFlag(params)
    }
}