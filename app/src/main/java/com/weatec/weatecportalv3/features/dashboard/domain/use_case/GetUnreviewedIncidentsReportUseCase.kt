package com.weatec.weatecportalv3.features.dashboard.domain.use_case

import com.weatec.weatecportalv3.features.dashboard.data.api.UnreviewedIncidentsReportResponse
import com.weatec.weatecportalv3.features.dashboard.domain.repository.DashboardRepository

class GetUnreviewedIncidentsReportUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(userId: Int): Result<UnreviewedIncidentsReportResponse>  {
        return dashboardRepository.getUnreviewedIncidentsReport(userId)
    }
}