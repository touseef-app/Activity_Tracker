package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.api.CloseMultipleIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class CloseMultipleIncidentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(body: CloseMultipleIncidentsRequest): Result<String> {
        return repository.closeMultipleIncidents(body)
    }
}