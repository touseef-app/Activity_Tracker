package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.incidents.data.api.CombineIncidentsRequest
import com.example.weatec.features.incidents.data.api.UpdateIncidentRequest
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class CombineIncidentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: CombineIncidentsRequest): Result<NoData> {
        return repository.combineIncident(params)
    }
}