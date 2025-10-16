package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetIncidentsStatusUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<List<IncidentStatus>> {
        return repository.getIncidentsStatus()
    }
}