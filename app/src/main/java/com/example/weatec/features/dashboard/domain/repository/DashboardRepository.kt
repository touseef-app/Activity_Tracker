package com.example.weatec.features.dashboard.domain.repository

import com.example.weatec.features.dashboard.data.api.OpenIncident
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.data.api.UnreviewedIncidentsReportResponse

interface DashboardRepository {
    suspend fun getIncidentStatusWise(): Result<List<StatusWiseIncident>>

    suspend fun getOpenIncidents(): Result<List<OpenIncident>>

    suspend fun getUnreviewedIncidentsReport(userId: Int): Result<UnreviewedIncidentsReportResponse>
}
