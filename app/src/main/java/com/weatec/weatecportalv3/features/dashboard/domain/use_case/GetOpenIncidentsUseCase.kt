package com.weatec.weatecportalv3.features.dashboard.domain.use_case

import com.weatec.weatecportalv3.features.dashboard.data.api.OpenIncident
import com.weatec.weatecportalv3.features.dashboard.domain.repository.DashboardRepository

class GetOpenIncidentsUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(): Result<List<OpenIncident>>  {
        return dashboardRepository.getOpenIncidents()
    }
}