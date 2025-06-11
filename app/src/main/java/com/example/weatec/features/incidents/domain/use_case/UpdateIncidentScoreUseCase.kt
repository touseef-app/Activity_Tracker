package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.incidents.data.api.UpdateIncidentScoreRequest
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class UpdateIncidentScoreUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: UpdateIncidentScoreRequest): Result<NoData> {
        return repository.updateIncidentScore(params)
    }
}