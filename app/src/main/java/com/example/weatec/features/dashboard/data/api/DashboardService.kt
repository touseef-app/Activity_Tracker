package com.example.weatec.features.dashboard.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface DashboardService {

    @GET(EndPoint.STATUS_WISE_INCIDENT)
    suspend fun getIncidentStatusWise(): Response<ApiResponse<List<StatusWiseIncident>>>

    @POST(EndPoint.FILTER_USERS)
    suspend fun getUsersForUnreviewedFilter(
        @Body filterInfo: UnreviewedFilterUsersInfo
    ): Response<ApiResponse<List<User>>>

    @GET(EndPoint.OPEN_INCIDENTS)
    suspend fun getOpenIncidents(): Response<ApiResponse<List<OpenIncident>>>

    @GET(EndPoint.GET_UNREVIEWED_INCIDENTS_REPORT)
    suspend fun getUnreviewedIncidentsReport(
        @Path("user_id") userId: Int
    ): Response<ApiResponse<UnreviewedIncidentsReportResponse>>

    private object EndPoint {
        const val STATUS_WISE_INCIDENT = "wmrc_dashboard/get_status_wise_incident_count"
        const val FILTER_USERS = "users/filter"
        const val OPEN_INCIDENTS = "wmrc_dashboard/get_user_wise_incident_count"
        const val GET_UNREVIEWED_INCIDENTS_REPORT = "wmrc_dashboard/get_dashboard_unreviewed_report/{user_id}"
    }
}