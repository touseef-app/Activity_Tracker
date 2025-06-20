package com.example.weatec.features.dashboard.domain.repository

import com.example.weatec.core.data.api.User
import com.example.weatec.features.dashboard.data.api.OpenIncident
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.data.api.UnreviewedFilterUsersInfo
import com.example.weatec.features.dashboard.data.api.UnreviewedIncidentsReportResponse

interface DashboardRepository {
    suspend fun getIncidentStatusWise(): Result<List<StatusWiseIncident>>

    suspend fun getUsersForUnreviewedFilter(filterInfo: UnreviewedFilterUsersInfo): Result<List<User>>

    suspend fun getOpenIncidents(): Result<List<OpenIncident>>

    suspend fun getUnreviewedIncidentsReport(userId: Int): Result<UnreviewedIncidentsReportResponse>
}
