package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.ScoreAdjustmentReason
import com.example.weatec.features.incidents.domain.repository.IncidentRepository


class GetScoreAdjustmentReasonsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<List<ScoreAdjustmentReason>> {
        return repository.getScoreAdjustmentReasons()
    }
}