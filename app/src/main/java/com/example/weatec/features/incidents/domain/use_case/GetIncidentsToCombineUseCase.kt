package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class GetIncidentsToCombineUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(
        incidentId: Int,
        userId: Int?,
        createdDate: String
    ): Result<List<Incident>> {
        return repository.getIncidentsToCombine(incidentId, userId, createdDate)
    }
}