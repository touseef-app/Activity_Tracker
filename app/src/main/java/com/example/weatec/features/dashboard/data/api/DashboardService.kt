package com.example.weatec.features.dashboard.data.api

import com.example.weatec.core.data.api.ApiResponse
import retrofit2.Response
import retrofit2.http.GET

interface DashboardService {

    @GET(EndPoint.STATUS_WISE_INCIDENT)
    suspend fun getIncidentStatusWise(): Response<ApiResponse<List<StatusWiseIncident>>>

    private object EndPoint {
        const val STATUS_WISE_INCIDENT = "wmrc_dashboard/get_status_wise_incident_count"
    }
}