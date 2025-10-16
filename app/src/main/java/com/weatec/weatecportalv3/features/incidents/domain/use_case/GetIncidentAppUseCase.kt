package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.IncidentApp
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository


class GetIncidentAppUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(incidentId: Int): Result<IncidentApp?> {
        return repository.getIncidentApp(incidentId)
    }
}