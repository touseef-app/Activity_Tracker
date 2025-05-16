package com.example.weatec.core.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.IncidentsRepository
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository
import com.example.weatec.features.devices.data.Device

class GetIncidentCommentsUseCase(private val incidentsRepository: IncidentsRepository) {
    suspend operator fun invoke(page: Int, perPage: Int): Result<PaginationResponse<List<CommentData>>>  {
        return incidentsRepository.getIncidentComments(page = page, perPage = perPage)
    }
}