package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.api.RuleAndScoreAdjustmentRequest
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class RequestRuleAndScoreAdjustmentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(request: RuleAndScoreAdjustmentRequest): Result<String> {
        return repository.requestRuleAndScoreAdjustment(request)
    }
}