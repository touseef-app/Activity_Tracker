package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsResponse
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository


class GetIncidentsFilteredWithEventsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: GetIncidentsRequest): Result<GetIncidentsResponse> {
        return repository.getIncidentsFilteredWithEvents(params)
    }
}