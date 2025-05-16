package com.example.weatec.features.dashboard.domain.use_case

import com.example.weatec.features.dashboard.data.api.OpenIncident
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository

class GetOpenIncidentsUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(): Result<List<OpenIncident>>  {
        return dashboardRepository.getOpenIncidents()
    }
}