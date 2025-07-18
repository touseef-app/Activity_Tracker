package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.settings.domain.repository.SettingsRepository


class GetScoreAdjustmentReasonsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<ScoreAdjustmentReason>> {
        return repository.getScoreAdjustmentReasons()
    }
}