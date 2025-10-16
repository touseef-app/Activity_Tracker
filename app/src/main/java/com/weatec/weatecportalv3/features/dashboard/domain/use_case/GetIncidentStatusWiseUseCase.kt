package com.weatec.weatecportalv3.features.dashboard.domain.use_case

import com.weatec.weatecportalv3.features.dashboard.data.api.StatusWiseIncident
import com.weatec.weatecportalv3.features.dashboard.domain.repository.DashboardRepository

class GetIncidentStatusWiseUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(): Result<List<StatusWiseIncident>>  {
        return dashboardRepository.getIncidentStatusWise()
    }
}