package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.incidents.data.api.CombineIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class CombineIncidentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: CombineIncidentsRequest): Result<NoData> {
        return repository.combineIncident(params)
    }
}