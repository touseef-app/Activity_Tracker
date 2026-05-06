package com.weatec.weatecportalv3.features.incidents.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.incidents.data.GuidelineCategory
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.IncidentApp
import com.weatec.weatecportalv3.features.incidents.data.IncidentLog
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.data.PresetComment
import com.weatec.weatecportalv3.features.incidents.data.api.CloseMultipleIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.CombineIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentLogsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsResponse
import com.weatec.weatecportalv3.features.incidents.data.api.RuleAndScoreAdjustmentRequest
import com.weatec.weatecportalv3.features.incidents.data.api.UnreviewedFlagsResponse
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentRequest
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentScoreRequest
import com.weatec.weatecportalv3.features.incidents.data.api.UpdatePresetCommentsOrderRequest

interface IncidentRepository {

    suspend fun getFilteredIncidents(params: GetIncidentsRequest):Result<GetIncidentsResponse>

    suspend fun getIncidentsFilteredWithEvents(params: GetIncidentsRequest):Result<GetIncidentsResponse>

    suspend fun getIncidentsStatus():Result<List<IncidentStatus>>

    suspend fun combineIncident(request: CombineIncidentsRequest):Result<NoData>

    suspend fun getIncidentApp(incidentId: Int):Result<IncidentApp?>

    suspend fun getIncidentLogs(request: GetIncidentLogsRequest):Result<PaginationResponse<List<IncidentLog>>>

    suspend fun getIncidentLogsWOPagination(request: GetIncidentLogsRequest):Result<List<IncidentLog>>

    suspend fun getIncidentsToCombine(incidentId: Int, userId: Int?, createdDate: String):Result<List<Incident>>

    suspend fun getIncidentDetails(incidentId: Int):Result<Incident>

    suspend fun updateIncident(request: UpdateIncidentRequest):Result<NoData>

    suspend fun getIncidentComments(incidentId: Int):Result<List<CommentData>>

    suspend fun getPresetComments():Result<List<PresetComment>>

    suspend fun getIncidentCommentsDashboard(page: Int, perPage: Int): Result<PaginationResponse<List<CommentData>>>

    suspend fun getUserIncidentCommentsDashboard(
        page: Int,
        perPage: Int,
        userId: Int
    ): Result<PaginationResponse<List<CommentData>>>

    suspend fun updatePresetComment(comment: PresetComment):Result<NoData>

    suspend fun deletePresetComment(comment: PresetComment):Result<NoData>

    suspend fun createPresetComment(comment: PresetComment):Result<NoData>

    suspend fun updatePresetCommentsOrder(params: UpdatePresetCommentsOrderRequest):Result<NoData>

    suspend fun updateIncidentScore(request: UpdateIncidentScoreRequest):Result<NoData>

    suspend fun getUnreviewedFlags(): Result<UnreviewedFlagsResponse>

    suspend fun skipIncident(incidentId: Int): Result<String>

    suspend fun requestRuleAndScoreAdjustment(request: RuleAndScoreAdjustmentRequest): Result<String>

    suspend fun getGuidelineCategories(): Result<List<GuidelineCategory>>

    suspend fun clearIncident(incidentId: Int, comment:String, deviceId: String): Result<String>

    suspend fun closeMultipleIncidents(body: CloseMultipleIncidentsRequest): Result<String>

    suspend fun getUserContacts(userId: Int, activeYN: String): Result<PaginationResponse<Map<ContactCategory, Contact>>>

    suspend fun addIncidentComment(comment: String, incidentId: Int, contactLinkId: String): Result<String>

}