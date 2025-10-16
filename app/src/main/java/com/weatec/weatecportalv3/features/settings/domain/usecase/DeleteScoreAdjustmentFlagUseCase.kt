package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository


class DeleteScoreAdjustmentFlagUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(flagId: Int): Result<NoData> {
        return repository.deleteScoreAdjustmentFlag(flagId)
    }
}