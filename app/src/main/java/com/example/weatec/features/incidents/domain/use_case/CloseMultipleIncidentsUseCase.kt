package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.api.CloseMultipleIncidentsRequest
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class CloseMultipleIncidentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(body: CloseMultipleIncidentsRequest): Result<String> {
        return repository.closeMultipleIncidents(body)
    }
}