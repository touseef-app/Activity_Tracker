package com.example.weatec.features.incidents.domain.repository

import android.R
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.ContactCategory
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.GuidelineCategory
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.data.IncidentApp
import com.example.weatec.features.incidents.data.IncidentStatus
import com.example.weatec.features.incidents.data.PresetComment
import com.example.weatec.features.incidents.data.api.CloseMultipleIncidentsRequest
import com.example.weatec.features.incidents.data.api.CombineIncidentsRequest
import com.example.weatec.features.settings.data.ScoreAdjustmentFlag
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.incidents.data.api.GetIncidentsRequest
import com.example.weatec.features.incidents.data.api.GetIncidentsResponse
import com.example.weatec.features.incidents.data.api.RuleAndScoreAdjustmentRequest
import com.example.weatec.features.incidents.data.api.UnreviewedFlagsResponse
import com.example.weatec.features.incidents.data.api.UpdateIncidentRequest
import com.example.weatec.features.incidents.data.api.UpdateIncidentScoreRequest
import com.example.weatec.features.incidents.data.api.UpdatePresetCommentsOrderRequest

interface IncidentRepository {

    suspend fun getFilteredIncidents(params: GetIncidentsRequest):Result<GetIncidentsResponse>

    suspend fun getIncidentsStatus():Result<List<IncidentStatus>>

    suspend fun combineIncident(request: CombineIncidentsRequest):Result<NoData>

    suspend fun getIncidentApp(incidentId: Int):Result<IncidentApp?>

    suspend fun getIncidentsToCombine(incidentId: Int, userId: Int, createdDate: String):Result<List<Incident>>

    suspend fun getIncidentDetails(incidentId: Int):Result<Incident>

    suspend fun updateIncident(request: UpdateIncidentRequest):Result<NoData>

    suspend fun getIncidentComments(incidentId: Int):Result<List<CommentData>>

    suspend fun getPresetComments():Result<List<PresetComment>>

    suspend fun getIncidentCommentsDashboard(page: Int, perPage: Int): Result<PaginationResponse<List<CommentData>>>

    suspend fun updatePresetComment(comment: PresetComment):Result<NoData>

    suspend fun deletePresetComment(comment: PresetComment):Result<NoData>

    suspend fun createPresetComment(comment: PresetComment):Result<NoData>

    suspend fun updatePresetCommentsOrder(params: UpdatePresetCommentsOrderRequest):Result<NoData>

    suspend fun updateIncidentScore(request: UpdateIncidentScoreRequest):Result<NoData>

    suspend fun getUnreviewedFlags(): Result<UnreviewedFlagsResponse>

    suspend fun skipIncident(incidentId: Int): Result<String>

    suspend fun requestRuleAndScoreAdjustment(request: RuleAndScoreAdjustmentRequest): Result<String>

    suspend fun getGuidelineCategories(): Result<List<GuidelineCategory>>

    suspend fun clearIncident(incidentId: Int): Result<String>

    suspend fun closeMultipleIncidents(body: CloseMultipleIncidentsRequest): Result<String>

    suspend fun getUserContacts(userId: Int, activeYN: String): Result<PaginationResponse<Map<ContactCategory, Contact>>>

}