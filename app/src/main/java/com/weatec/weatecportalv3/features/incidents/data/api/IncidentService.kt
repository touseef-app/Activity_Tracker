package com.weatec.weatecportalv3.features.incidents.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.incidents.data.GuidelineCategory
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.IncidentApp
import com.weatec.weatecportalv3.features.incidents.data.IncidentLog
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.data.PresetComment
import com.weatec.weatecportalv3.features.users.data.api.UserContactData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query


interface IncidentService {

    @POST(EndPoint.GET_FILTERED_INCIDENTS)
    suspend fun getFilteredIncidents(
        @Body body: GetIncidentsRequest
    ): Response<ApiResponse<GetIncidentsResponse>>

    @POST(EndPoint.FILTER_WITH_EVENTS)
    suspend fun getIncidentsFilteredWithEvents(
        @Body body: GetIncidentsRequest
    ): Response<ApiResponse<GetIncidentsResponse>>

    @GET(EndPoint.GET_INCIDENTS_STATUS)
    suspend fun getIncidentsStatus(): Response<ApiResponse<List<IncidentStatus>>>

    @GET(EndPoint.GET_INCIDENT)
    suspend fun getIncidentDetails(@Path("incident_id") eventId: Int): Response<ApiResponse<GetIncidentsResponse>>

    @POST(EndPoint.UPDATE_INCIDENT)
    suspend fun updateIncident(
        @Path("incident_id") eventId: Int,
        @Body body: UpdateIncidentRequest
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_INCIDENT_COMMENTS)
    suspend fun getIncidentComments(@Path("incident_id") eventId: Int): Response<ApiResponse<List<CommentData>>>

    @GET(EndPoint.GET_PRESET_COMMENTS)
    suspend fun getPresetComments(): Response<ApiResponse<List<PresetComment>>>

    @GET(EndPoint.INCIDENT_COMMENTS)
    suspend fun getIncidentComments(
        @Query("per_page") perPage: Int,
        @Query("page") page: Int,
    ): Response<ApiResponse<PaginationResponse<List<CommentData>>>>

    @GET(EndPoint.INCIDENT_USER_COMMENTS)
    suspend fun getUserIncidentComments(
        @Query("per_page") perPage: Int,
        @Query("page") page: Int,
        @Query("user_id") userId: Int,
    ): Response<ApiResponse<PaginationResponse<List<CommentData>>>>

    @POST(EndPoint.UPDATE_PRESET_COMMENT)
    suspend fun updatePresetComment(
        @Path("comment_id") commentId: Int,
        @Body body: PresetComment
    ): Response<ApiResponse<NoData>>

    @POST(EndPoint.CREATE_PRESET_COMMENT)
    suspend fun createPresetComment(@Body body: PresetComment): Response<ApiResponse<NoData>>

    @POST(EndPoint.REORDER_PRESET_COMMENT)
    suspend fun updatePresetCommentsOrder(@Body body: UpdatePresetCommentsOrderRequest): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.DELETE_PRESET_COMMENT)
    suspend fun deletePresetComment(@Path("comment_id") commentId: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.UPDATE_INCIDENT_SCORE)
    suspend fun updateIncidentScore(
        @Path("incident_id") eventId: Int,
        @Body body: UpdateIncidentScoreRequest
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_UNREVIEWED_FLAGS)
    suspend fun getUnreviewedFlags(): Response<ApiResponse<UnreviewedFlagsResponse>>

    @POST(EndPoint.SKIP_INCIDENT)
    suspend fun skipIncident(@Path("incident_id") incidentId: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.UNREVIEWED_FLAG_RULE_ADJUSTMENT)
    suspend fun requestRuleAndScoreAdjustment(
        @Path("incident_id") incidentId: Int,
        @Body body: RuleAndScoreAdjustmentRequest
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_GUIDELINE_CATEGORIES)
    suspend fun getGuidelineCategories(): Response<ApiResponse<List<GuidelineCategory>>>

    @POST(EndPoint.CLEAR_INCIDENT)
    suspend fun clearIncident(
        @Path("incident_id") incidentId: Int,
        @Body body: ClearIncidentRequest
        ): Response<ApiResponse<NoData>>

    @PUT(EndPoint.CLOSE_MULTIPLE_INCIDENTS)
    suspend fun closeMultipleIncidents(@Body body: CloseMultipleIncidentsRequest): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_USER_CONTACTS)
    suspend fun getUserContacts(
        @Path("user_id") userId: Int,
        @Query("activ_yn") activeYN: String,
    ): Response<ApiResponse<PaginationResponse<List<UserContactData>>>>

    @GET(EndPoint.GET_INCIDENTS_TO_COMBINE)
    suspend fun getIncidentsToCombine(
        @Path("incident_id") incidentId: Int,
        @Query("user_id") userId: Int?,
        @Query("creat_dt") createdDate: String,
    ): Response<ApiResponse<List<Incident>>>

    @POST(EndPoint.COMBINE_INCIDENTS)
    suspend fun combineIncidents(
        @Path("incident_id") incidentId: Int,
        @Body body: CombineIncidentsRequest
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_INCIDENT_APP)
    suspend fun getIncidentApp(
        @Path("incident_id") incidentId: Int,
    ): Response<ApiResponse<List<IncidentApp>>>

    @POST(EndPoint.GET_INCIDENT_LOGS)
    suspend fun getIncidentLogs(
        @Body body: GetIncidentLogsRequest
    ): Response<ApiResponse<PaginationResponse<List<IncidentLog>>>>

    @POST(EndPoint.GET_INCIDENT_LOGS)
    suspend fun getIncidentLogsWOPagination(
        @Body body: GetIncidentLogsRequest
    ): Response<ApiResponse<List<IncidentLog>>>

    @POST(EndPoint.INCIDENT_ADD_COMMENT)
    suspend fun addIncidentComment(
        @Path("incident_id") incidentId: Int,
        @Body body: AddIncidentCommentRequest
    ): Response<ApiResponse<NoData>>

    companion object EndPoint {
        const val GET_USER_CONTACTS = "users/get_user_contacts/{user_id}"
        const val GET_FILTERED_INCIDENTS = "incidents/filter"
        const val GET_INCIDENTS_STATUS = "ref_status?activ_yn=Y&pagination=false&sort=description_tx&order=asc"
        const val GET_INCIDENT = "incidents/{incident_id}"
        const val UPDATE_INCIDENT = "incidents/{incident_id}"
        const val GET_INCIDENT_COMMENTS = "incidents/get_incident_comments/{incident_id}?sort=creat_dt&order=desc"
        const val GET_PRESET_COMMENTS = "comments_preset?pagination=false"
        const val INCIDENT_COMMENTS = "wmrc_dashboard/getComments"
        const val INCIDENT_USER_COMMENTS = "wmrc_dashboard/getCommentsUserWise"
        const val DELETE_PRESET_COMMENT = "comments_preset/{comment_id}"
        const val UPDATE_PRESET_COMMENT = "comments_preset/{comment_id}"
        const val CREATE_PRESET_COMMENT = "comments_preset"
        const val REORDER_PRESET_COMMENT = "comments_preset/reorder"
        const val UPDATE_INCIDENT_SCORE = "incidents/adjust_score/{incident_id}"
        const val GET_UNREVIEWED_FLAGS = "unreviewed_flags/get_incident"
        const val SKIP_INCIDENT = "unreviewed_flags/skip_incident/{incident_id}"
        const val UNREVIEWED_FLAG_RULE_ADJUSTMENT =
            "unreviewed_flags/score_adjustment/{incident_id}"
        const val GET_GUIDELINE_CATEGORIES = "weatec_category?pagination=false"
        const val CLEAR_INCIDENT = "unreviewed_flags/clear_incident/{incident_id}"
        const val CLOSE_MULTIPLE_INCIDENTS = "incidents/close_multiple_incidents"
        const val GET_INCIDENTS_TO_COMBINE = "incidents/get_incendents_to_combine/{incident_id}"
        const val COMBINE_INCIDENTS = "incidents/combine_incidents/{incident_id}"
        const val GET_INCIDENT_APP = "incidents/get_incident_app/{incident_id}"
        const val GET_INCIDENT_LOGS = "log/filter"
        const val INCIDENT_ADD_COMMENT = "incidents/add_comment/{incident_id}"
        const val FILTER_WITH_EVENTS = "incidents/filter_with_events"
    }
}