package com.example.weatec.features.incidents.data.api

import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.GuidelineCategory
import com.example.weatec.features.incidents.data.ScoreAdjustmentReason
import com.example.weatec.features.incidents.data.IncidentStatus
import com.example.weatec.features.incidents.data.PresetComment
import com.example.weatec.features.incidents.data.RefLevel
import com.example.weatec.features.incidents.data.ScoreAdjustmentFlag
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

    @GET(EndPoint.GET_REF_LEVELS)
    suspend fun getRefLevels(): Response<ApiResponse<List<RefLevel>>>

    @GET(EndPoint.GET_INCIDENT)
    suspend fun getIncidentDetails(@Path("incident_id") eventId: Int): Response<ApiResponse<GetIncidentsResponse>>

    @POST(EndPoint.UPDATE_INCIDENT)
    suspend fun updateIncident(@Path("incident_id") eventId: Int, @Body body: UpdateIncidentRequest): Response<ApiResponse<NoData>>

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

    @GET(EndPoint.GET_SCORE_ADJUSTMENT_FLAGS)
    suspend fun getScoreAdjustmentFlags(): Response<ApiResponse<List<ScoreAdjustmentFlag>>>

    @GET(EndPoint.GET_SCORE_ADJUSTMENT_REASONS)
    suspend fun getScoreAdjustmentReasons(): Response<ApiResponse<List<ScoreAdjustmentReason>>>

    @POST(EndPoint.UPDATE_INCIDENT_SCORE)
    suspend fun updateIncidentScore(@Path("incident_id") eventId: Int, @Body body: UpdateIncidentScoreRequest): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_UNREVIEWED_FLAGS)
    suspend fun getUnreviewedFlags(): Response<ApiResponse<UnreviewedFlagsResponse>>

    @POST(EndPoint.SKIP_INCIDENT)
    suspend fun skipIncident(@Path("incident_id") incidentId: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.UNREVIEWED_FLAG_RULE_ADJUSTMENT)
    suspend fun requestRuleAndScoreAdjustment(@Path("incident_id") incidentId: Int, body: RuleAndScoreAdjustmentRequest): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_GUIDELINE_CATEGORIES)
    suspend fun getGuidelineCategories(): Response<ApiResponse<List<GuidelineCategory>>>

    @POST(EndPoint.CLEAR_INCIDENT)
    suspend fun clearIncident(@Path("incident_id") incidentId: Int): Response<ApiResponse<NoData>>

    companion object EndPoint {
        const val GET_FILTERED_INCIDENTS = "incidents/filter"
        const val GET_REF_LEVELS = "ref_levels?pagination=false"
        const val GET_INCIDENTS_STATUS = "ref_status?pagination=false"
        const val GET_INCIDENT = "incidents/{incident_id}"
        const val UPDATE_INCIDENT = "incidents/{incident_id}"
        const val GET_INCIDENT_COMMENTS = "incidents/get_incident_comments/{incident_id}"
        const val GET_PRESET_COMMENTS = "comments_preset?pagination=false"
        const val INCIDENT_COMMENTS = "wmrc_dashboard/getComments"
        const val DELETE_PRESET_COMMENT = "comments_preset/{comment_id}"
        const val UPDATE_PRESET_COMMENT = "comments_preset/{comment_id}"
        const val CREATE_PRESET_COMMENT = "comments_preset"
        const val REORDER_PRESET_COMMENT = "comments_preset/reorder"
        const val GET_SCORE_ADJUSTMENT_FLAGS = "score_adjustment_flags?pagination=false"
        const val GET_SCORE_ADJUSTMENT_REASONS = "score_adjustment_reason?pagination=false"
        const val UPDATE_INCIDENT_SCORE = "incidents/adjust_score/{incident_id}"
        const val GET_UNREVIEWED_FLAGS = "unreviewed_flags/get_incident"
        const val SKIP_INCIDENT = "unreviewed_flags/skip_incident/{incident_id}"
        const val UNREVIEWED_FLAG_RULE_ADJUSTMENT = "unreviewed_flags/score_adjustment/{incident_id}"
        const val GET_GUIDELINE_CATEGORIES = "weatec_category?pagination=false"
        const val CLEAR_INCIDENT = "unreviewed_flags/clear_incident/{incident_id}"
    }
}