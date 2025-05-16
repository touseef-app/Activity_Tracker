package com.example.weatec.core.data.api

import com.example.weatec.features.dashboard.data.api.CommentData
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface IncidentService {

    @GET(EndPoint.INCIDENT_COMMENTS)
    suspend fun getIncidentComments(
        @Query("per_page") perPage: Int,
        @Query("page") page: Int,
    ): Response<ApiResponse<PaginationResponse<List<CommentData>>>>

    private object EndPoint {
        const val INCIDENT_COMMENTS = "wmrc_dashboard/getComments"
    }

}