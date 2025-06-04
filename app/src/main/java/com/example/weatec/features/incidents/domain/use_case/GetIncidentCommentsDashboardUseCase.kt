package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class GetIncidentCommentsDashboardUseCase(private val incidentsRepository: IncidentRepository) {
    suspend operator fun invoke(
        page: Int,
        perPage: Int
    ): Result<PaginationResponse<List<CommentData>>> {
        return incidentsRepository.getIncidentCommentsDashboard(page = page, perPage = perPage)
    }
}