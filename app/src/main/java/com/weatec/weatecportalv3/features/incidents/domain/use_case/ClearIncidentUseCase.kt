package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class ClearIncidentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(incidentId: Int, comment: String, deviceId: String): Result<String> {
        return repository.clearIncident(incidentId, comment = comment, deviceId = deviceId)
    }
}