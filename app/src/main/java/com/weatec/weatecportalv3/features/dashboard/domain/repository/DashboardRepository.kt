package com.weatec.weatecportalv3.features.dashboard.domain.repository

import com.weatec.weatecportalv3.features.dashboard.data.api.OpenIncident
import com.weatec.weatecportalv3.features.dashboard.data.api.StatusWiseIncident
import com.weatec.weatecportalv3.features.dashboard.data.api.UnreviewedIncidentsReportResponse

interface DashboardRepository {
    suspend fun getIncidentStatusWise(): Result<List<StatusWiseIncident>>

    suspend fun getOpenIncidents(): Result<List<OpenIncident>>

    suspend fun getUnreviewedIncidentsReport(userId: Int): Result<UnreviewedIncidentsReportResponse>
}
