package com.example.weatec.features.dashboard.data

import android.content.Context
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.dashboard.data.api.DashboardService
import com.example.weatec.features.dashboard.data.api.OpenIncident
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.data.api.UnreviewedFilterUsersInfo
import com.example.weatec.features.dashboard.data.api.UnreviewedIncidentsReportResponse
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository

class DashboardRepositoryImpl(
    private val context: Context,
    private val dashboardService: DashboardService
) : DashboardRepository, BaseRepository(context = context) {

    override suspend fun getIncidentStatusWise(): Result<List<StatusWiseIncident>> {
        return getResult(
            apiCall = { dashboardService.getIncidentStatusWise() },
            mapper = {
                it.data
            })
    }

    override suspend fun getUsersForUnreviewedFilter(filterInfo: UnreviewedFilterUsersInfo): Result<List<User>> {
        return getResult(
            apiCall = { dashboardService.getUsersForUnreviewedFilter(filterInfo = filterInfo) },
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