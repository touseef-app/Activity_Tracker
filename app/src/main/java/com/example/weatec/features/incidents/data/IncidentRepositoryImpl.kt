package com.example.weatec.features.incidents.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.api.GetIncidentsRequest
import com.example.weatec.features.incidents.data.api.GetIncidentsResponse
import com.example.weatec.features.incidents.data.api.IncidentService
import com.example.weatec.features.incidents.data.api.RuleAndScoreAdjustmentRequest
import com.example.weatec.features.incidents.data.api.UnreviewedFlagsResponse
import com.example.weatec.features.incidents.data.api.UpdateIncidentRequest
import com.example.weatec.features.incidents.data.api.UpdateIncidentScoreRequest
import com.example.weatec.features.incidents.data.api.UpdatePresetCommentsOrderRequest
import com.example.weatec.features.incidents.domain.repository.IncidentRepository


class IncidentRepositoryImpl(
    private val context: Context,
    private val service: IncidentService
) : IncidentRepository, BaseRepository(context = context) {

    override suspend fun getFilteredIncidents(params: GetIncidentsRequest): Result<GetIncidentsResponse> {
        return getResult(
            apiCall = { service.getFilteredIncidents(params) },
            mapper = { it.data }
        )

    }

    override suspend fun getIncidentsStatus(): Result<List<IncidentStatus>> {
        return getResult(
            apiCall = { service.getIncidentsStatus() },
            mapper = { it.data }
        )
    }

    override suspend fun getRefLevels():Result<List<RefLevel>> {
        return getResult(
            apiCall = { service.getRefLevels() },
            mapper = { it.data }
        )
    }

    override suspend fun getIncidentDetails(incidentId: Int): Result<Incident> {
        return getResult(
            apiCall = { service.getIncidentDetails(incidentId) },
            mapper = { it.data.data?.first() ?: Incident() }
        )
    }

    override suspend fun updateIncident(request: UpdateIncidentRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updateIncident(request.id, request) },
            mapper = { it.data }
        )
    }

    override suspend fun updateIncidentScore(request: UpdateIncidentScoreRequest):Result<NoData> {
        return getResult(
            apiCall = { service.updateIncidentScore(request.id, request) },
            mapper = { it.data }
        )
    }

    override suspend fun getScoreAdjustmentReasons(): Result<List<ScoreAdjustmentReason>> {
        return getResult(
            apiCall = { service.getScoreAdjustmentReasons() },
            mapper = { it.data }
        )
    }

    override suspend fun getScoreAdjustmentFlags(): Result<List<ScoreAdjustmentFlag>> {
        return getResult(
            apiCall = { service.getScoreAdjustmentFlags() },
            mapper = { it.data }
        )
    }

    override suspend fun getIncidentComments(incidentId: Int): Result<List<CommentData>> {
        return getResult(
            apiCall = { service.getIncidentComments(incidentId) },
            mapper = { it.data }
        )
    }

    override suspend fun getPresetComments(): Result<List<PresetComment>> {
        return getResult(
            apiCall = { service.getPresetComments() },
            mapper = { it.data }
        )
    }

    override suspend fun getIncidentCommentsDashboard(
        page: Int,
        perPage: Int
    ): Result<PaginationResponse<List<CommentData>>> {
        return getResult(
            apiCall = { service.getIncidentComments(page = page, perPage = perPage) },
            mapper = {
                it.data
            })
    }

    override suspend fun updatePresetComment(comment: PresetComment): Result<NoData> {
        return getResult(
            apiCall = { service.updatePresetComment(commentId = comment.id ?: 0, body = comment) },
            mapper = {
                it.data
            })
    }

    override suspend fun deletePresetComment(comment: PresetComment): Result<NoData> {
        return getResult(
            apiCall = { service.deletePresetComment(commentId = comment.id ?: 0) },
            mapper = {
                it.data
            })
    }

    override suspend fun createPresetComment(comment: PresetComment): Result<NoData> {
        return getResult(
            apiCall = { service.createPresetComment(comment) },
            mapper = {
                it.data
            })
    }

    override suspend fun updatePresetCommentsOrder(params: UpdatePresetCommentsOrderRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updatePresetCommentsOrder(params) },
            mapper = {
                it.data
            })
    }

    override suspend fun getUnreviewedFlags(): Result<UnreviewedFlagsResponse> {
        return getResult(
            apiCall = { service.getUnreviewedFlags() },
            mapper = { it.data }
        )
    }

    override suspend fun skipIncident(incidentId: Int): Result<String> {
        return getResult(
            apiCall = { service.skipIncident(incidentId) },
            mapper = { it.message }
        )
    }

    override suspend fun requestRuleAndScoreAdjustment(
        request: RuleAndScoreAdjustmentRequest
    ): Result<String> {
        return getResult(
            apiCall = { service.requestRuleAndScoreAdjustment(request.incidentId, request) },
            mapper = { it.message }
        )
    }

    override suspend fun getGuidelineCategories(): Result<List<GuidelineCategory>> {
        return getResult(
            apiCall = { service.getGuidelineCategories() },
            mapper = { it.data }
        )
    }

    override suspend fun clearIncident(incidentId: Int): Result<String> {
        return getResult(
            apiCall = { service.clearIncident(incidentId) },
            mapper = { it.message }
        )
    }
}