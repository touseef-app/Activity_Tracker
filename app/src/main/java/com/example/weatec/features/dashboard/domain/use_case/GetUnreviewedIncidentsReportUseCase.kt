package com.example.weatec.features.dashboard.domain.use_case

import com.example.weatec.features.dashboard.data.api.UnreviewedIncidentsReportResponse
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository

class GetUnreviewedIncidentsReportUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(userId: Int): Result<UnreviewedIncidentsReportResponse>  {
        return dashboardRepository.getUnreviewedIncidentsReport(userId)
    }
}