package com.example.weatec.features.incidents.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.IncidentStatus
import com.example.weatec.features.incidents.data.PresetComment
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query


interface IncidentService {

    @POST(EndPoint.GET_FILTERED_INCIDENTS)
    suspend fun getFilteredIncidents(
        @Body body: GetIncidentsRequest
    ): Response<ApiResponse<GetIncidentsResponse>>

    @GET(EndPoint.GET_INCIDENTS_STATUS)
    suspend fun getIncidentsStatus(): Response<ApiResponse<List<IncidentStatus>>>

    @GET(EndPoint.GET_INCIDENT)
    suspend fun getIncidentDetails(@Path("incident_id") eventId: Int): Response<ApiResponse<GetIncidentsResponse>>

    @GET(EndPoint.GET_INCIDENT_COMMENTS)
    suspend fun getIncidentComments(@Path("incident_id") eventId: Int): Response<ApiResponse<List<CommentData>>>

    @GET(EndPoint.GET_PRESET_COMMENTS)
    suspend fun getPresetComments(): Response<ApiResponse<List<PresetComment>>>

    @GET(EndPoint.INCIDENT_COMMENTS)
    suspend fun getIncidentComments(
        @Query("per_page") perPage: Int,
        @Query("page") page: Int,
    ): Response<ApiResponse<PaginationResponse<List<CommentData>>>>

    @POST(EndPoint.UPDATE_PRESET_COMMENT)
    suspend fun updatePresetComment(@Path("comment_id") commentId: Int, @Body body: PresetComment): Response<ApiResponse<NoData>>

    @POST(EndPoint.CREATE_PRESET_COMMENT)
    suspend fun createPresetComment(@Body body: PresetComment): Response<ApiResponse<NoData>>

    @POST(EndPoint.REORDER_PRESET_COMMENT)
    suspend fun updatePresetCommentsOrder(@Body body: UpdatePresetCommentsOrderRequest): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.DELETE_PRESET_COMMENT)
    suspend fun deletePresetComment(@Path("comment_id") commentId: Int): Response<ApiResponse<NoData>>

    companion object EndPoint {
        const val GET_FILTERED_INCIDENTS = "incidents/filter"
        const val GET_INCIDENTS_STATUS = "ref_status?pagination=false"
        const val GET_INCIDENT = "incidents/{incident_id}"
        const val GET_INCIDENT_COMMENTS = "incidents/get_incident_comments/{incident_id}"
        const val GET_PRESET_COMMENTS = "comments_preset?pagination=false"
        const val INCIDENT_COMMENTS = "wmrc_dashboard/getComments"
        const val DELETE_PRESET_COMMENT = "comments_preset/{comment_id}"
        const val UPDATE_PRESET_COMMENT = "comments_preset/{comment_id}"
        const val CREATE_PRESET_COMMENT = "comments_preset"
        const val REORDER_PRESET_COMMENT = "comments_preset/reorder"
    }
}