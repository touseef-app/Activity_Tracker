package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.api.RuleAndScoreAdjustmentRequest
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class RequestRuleAndScoreAdjustmentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(request: RuleAndScoreAdjustmentRequest): Result<String> {
        return repository.requestRuleAndScoreAdjustment(request)
    }
}