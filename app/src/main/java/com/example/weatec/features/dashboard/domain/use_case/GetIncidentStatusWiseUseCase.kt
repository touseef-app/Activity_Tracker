package com.example.weatec.features.dashboard.domain.use_case

import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow

class GetIncidentStatusWiseUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(): Flow<ApiResource<ApiResponse<List<StatusWiseIncident>>>> {
        return dashboardRepository.getIncidentStatusWise()
    }
}