package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetUserIncidentCommentsDashboardUseCase(private val incidentsRepository: IncidentRepository) {
    suspend operator fun invoke(
        page: Int,
        perPage: Int,
        userId: Int,
    ): Result<PaginationResponse<List<CommentData>>> {
        return incidentsRepository.getUserIncidentCommentsDashboard(page = page, perPage = perPage, userId = userId)
    }
}