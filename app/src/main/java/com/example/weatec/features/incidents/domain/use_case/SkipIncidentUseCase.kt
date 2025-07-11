package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class SkipIncidentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(incidentId: Int): Result<String> {
        return repository.skipIncident(incidentId)
    }
}