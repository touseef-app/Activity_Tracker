package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class ClearIncidentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(incidentId: Int, comment: String): Result<String> {
        return repository.clearIncident(incidentId, comment = comment)
    }
}