package com.weatec.weatecportalv3.features.settings.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.settings.domain.repository.SettingsRepository


class DeleteScoreAdjustmentReasonUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(reasonId: Int): Result<NoData> {
        return repository.deleteScoreAdjustmentReason(reasonId)
    }
}