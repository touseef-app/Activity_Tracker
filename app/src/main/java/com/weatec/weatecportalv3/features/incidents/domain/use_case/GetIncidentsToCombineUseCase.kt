package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetIncidentsToCombineUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(
        incidentId: Int,
        userId: Int?,
        createdDate: String
    ): Result<List<Incident>> {
        return repository.getIncidentsToCombine(incidentId, userId, createdDate)
    }
}