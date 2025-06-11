package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.incidents.data.api.UpdateIncidentRequest
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class UpdateIncidentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: UpdateIncidentRequest): Result<NoData> {
        return repository.updateIncident(params)
    }
}