package com.weatec.weatecportalv3.features.dashboard.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.dashboard.data.api.DashboardService
import com.weatec.weatecportalv3.features.dashboard.data.api.DismissCommentsRequest
import com.weatec.weatecportalv3.features.dashboard.data.api.OpenIncident
import com.weatec.weatecportalv3.features.dashboard.data.api.StatusWiseIncident
import com.weatec.weatecportalv3.features.dashboard.data.api.UnreviewedIncidentsReportResponse
import com.weatec.weatecportalv3.features.dashboard.domain.repository.DashboardRepository

class DashboardRepositoryImpl(
    private val context: Context,
    private val dashboardService: DashboardService
) : DashboardRepository, BaseRepository(context = context) {

    override suspend fun dismissComments(params: DismissCommentsRequest): Result<NoData> {
        return getResult(
            apiCall = { dashboardService.dismissComments(params) },
            mapper = {
                it.data
            })
    }

    override suspend fun getIncidentStatusWise(): Result<List<StatusWiseIncident>> {
        return getResult(
            apiCall = { dashboardService.getIncidentStatusWise() },
            mapper = {
                it.data
            })
    }

    override suspend fun getOpenIncidents(): Result<List<OpenIncident>> {
        return getResult(
            apiCall = { dashboardService.getOpenIncidents() },
            mapper = {
                it.data
            })
    }

    override suspend fun getUnreviewedIncidentsReport(userId: Int): Result<UnreviewedIncidentsReportResponse> {
        return getResult(
            apiCall = { dashboardService.getUnreviewedIncidentsReport(userId) },
            mapper = { it.data }
        )
    }
}