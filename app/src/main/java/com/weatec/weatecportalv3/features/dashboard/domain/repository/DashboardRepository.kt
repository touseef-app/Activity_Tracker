package com.weatec.weatecportalv3.features.dashboard.domain.repository

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.dashboard.data.api.DismissCommentsRequest
import com.weatec.weatecportalv3.features.dashboard.data.api.OpenIncident
import com.weatec.weatecportalv3.features.dashboard.data.api.StatusWiseIncident
import com.weatec.weatecportalv3.features.dashboard.data.api.UnreviewedIncidentsReportResponse
import retrofit2.Response
import retrofit2.http.Body

interface DashboardRepository {
    suspend fun getIncidentStatusWise(): Result<List<StatusWiseIncident>>

    suspend fun getOpenIncidents(): Result<List<OpenIncident>>

    suspend fun getUnreviewedIncidentsReport(userId: Int): Result<UnreviewedIncidentsReportResponse>

    suspend fun dismissComments(params: DismissCommentsRequest): Result<NoData>
}
