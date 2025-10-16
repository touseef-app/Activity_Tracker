package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentScoreRequest
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class UpdateIncidentScoreUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: UpdateIncidentScoreRequest): Result<NoData> {
        return repository.updateIncidentScore(params)
    }
}