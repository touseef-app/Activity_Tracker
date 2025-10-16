package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository


class GetIncidentDetailsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(incidentId: Int): Result<Incident> {
        return repository.getIncidentDetails(incidentId)
    }
}