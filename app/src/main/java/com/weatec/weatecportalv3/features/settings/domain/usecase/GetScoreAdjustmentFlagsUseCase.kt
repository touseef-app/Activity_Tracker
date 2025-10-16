package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentFlag
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository

class GetScoreAdjustmentFlagsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<ScoreAdjustmentFlag>> {
        return repository.getScoreAdjustmentFlags()
    }
}