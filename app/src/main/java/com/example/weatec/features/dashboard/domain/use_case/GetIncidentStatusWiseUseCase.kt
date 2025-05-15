package com.example.weatec.features.dashboard.domain.use_case

import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository

class GetIncidentStatusWiseUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(): Result<List<StatusWiseIncident>>  {
        return dashboardRepository.getIncidentStatusWise()
    }
}