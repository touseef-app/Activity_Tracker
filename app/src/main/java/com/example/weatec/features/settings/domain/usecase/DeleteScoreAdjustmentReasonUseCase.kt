package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class DeleteScoreAdjustmentReasonUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(reasonId: Int): Result<NoData> {
        return repository.deleteScoreAdjustmentReason(reasonId)
    }
}