package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.api.GetIncidentsRequest
import com.example.weatec.features.incidents.data.api.GetIncidentsResponse
import com.example.weatec.features.incidents.domain.repository.IncidentRepository


class GetFilteredIncidentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: GetIncidentsRequest): Result<GetIncidentsResponse> {
        return repository.getFilteredIncidents(params)
    }
}