package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetIncidentCommentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(incidentId: Int): Result<List<CommentData>> {
        return repository.getIncidentComments(incidentId)
    }
}