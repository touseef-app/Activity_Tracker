package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class GetIncidentCommentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(incidentId: Int): Result<List<CommentData>> {
        return repository.getIncidentComments(incidentId)
    }
}