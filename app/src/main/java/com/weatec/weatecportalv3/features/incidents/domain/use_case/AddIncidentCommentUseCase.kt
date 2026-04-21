package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class AddIncidentCommentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(comment: String, incidentId: Int, contactLinkId: String): Result<String> {
        return repository.addIncidentComment(comment = comment, incidentId =  incidentId, contactLinkId = contactLinkId)
    }
}