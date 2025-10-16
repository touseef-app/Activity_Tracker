package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentRequest
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class UpdateIncidentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: UpdateIncidentRequest): Result<NoData> {
        return repository.updateIncident(params)
    }
}