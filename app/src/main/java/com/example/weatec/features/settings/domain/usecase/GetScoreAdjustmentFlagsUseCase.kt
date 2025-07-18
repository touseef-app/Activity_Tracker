package com.example.weatec.features.settings.domain.usecase

import com.example.weatec.features.settings.data.ScoreAdjustmentFlag
import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.settings.domain.repository.SettingsRepository

class GetScoreAdjustmentFlagsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Result<List<ScoreAdjustmentFlag>> {
        return repository.getScoreAdjustmentFlags()
    }
}