package com.weatec.weatecportalv3.features.incidents.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.incidents.data.api.AddIncidentCommentRequest
import com.weatec.weatecportalv3.features.incidents.data.api.ClearIncidentRequest
import com.weatec.weatecportalv3.features.incidents.data.api.CloseMultipleIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.CombineIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentLogsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentsResponse
import com.weatec.weatecportalv3.features.incidents.data.api.IncidentService
import com.weatec.weatecportalv3.features.incidents.data.api.RuleAndScoreAdjustmentRequest
import com.weatec.weatecportalv3.features.incidents.data.api.UnreviewedFlagsResponse
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentRequest
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentScoreRequest
import com.weatec.weatecportalv3.features.incidents.data.api.UpdatePresetCommentsOrderRequest
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository
import com.weatec.weatecportalv3.features.users.data.api.UserContactData
import kotlin.collections.orEmpty


class IncidentRepositoryImpl(
    private val context: Context,
    private val service: IncidentService
) : IncidentRepository, BaseRepository(context = context) {

    override suspend fun getIncidentLogsWOPagination(request: GetIncidentLogsRequest):Result<List<IncidentLog>> {
        return getResult(
            apiCall = { service.getIncidentLogsWOPagination(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getIncidentLogs(request: GetIncidentLogsRequest):Result<PaginationResponse<List<IncidentLog>>> {
        return getResult(
            apiCall = { service.getIncidentLogs(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getIncidentApp(incidentId: Int):Result<IncidentApp?> {
        return getResult(
            apiCall = { service.getIncidentApp(incidentId) },
            mapper = { it.data.firstOrNull() }
        )
    }

    override suspend fun combineIncident(request: CombineIncidentsRequest):Result<NoData> {
        return getResult(
            apiCall = { service.combineIncidents(request.incidentId, request) },
            mapper = { it.data }
        )
    }

    override suspend fun getIncidentsToCombine(
        incidentId: Int,
        userId: Int?,
        createdDate: String
    ): Result<List<Incident>> {
        return getResult(
            apiCall = {
                service.getIncidentsToCombine(
                    incidentId,
                    userId = userId,
                    createdDate = createdDate
                )
            },
            mapper = { it.data }
        )
    }

    override suspend fun getFilteredIncidents(params: GetIncidentsRequest): Result<GetIncidentsResponse> {
        return getResult(
            apiCall = { service.getFilteredIncidents(params) },
            mapper = { it.data }
        )

    }

    override suspend fun getIncidentsFilteredWithEvents(params: GetIncidentsRequest): Result<GetIncidentsResponse> {
        return getResult(
            apiCall = { service.getIncidentsFilteredWithEvents(params) },
            mapper = { it.data }
        )
    }

    override suspend fun getIncidentsStatus(): Result<List<IncidentStatus>> {
        return getResult(
            apiCall = { service.getIncidentsStatus() },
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

    override suspend fun updateIncidentScore(request: UpdateIncidentScoreRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updateIncidentScore(request.id, request) },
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

    override suspend fun getUserIncidentCommentsDashboard(
        page: Int,
        perPage: Int,
        userId: Int
    ): Result<PaginationResponse<List<CommentData>>> {
        return getResult(
            apiCall = { service.getUserIncidentComments(page = page, perPage = perPage,
                userId = userId
            ) },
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

    override suspend fun clearIncident(incidentId: Int, comment: String, deviceId: String): Result<String> {
        return getResult(
            apiCall = { service.clearIncident(incidentId, body = ClearIncidentRequest(comment = comment, deviceId = deviceId)) },
            mapper = { it.message }
        )
    }

    override suspend fun closeMultipleIncidents(body: CloseMultipleIncidentsRequest): Result<String> {
        return getResult(
            apiCall = { service.closeMultipleIncidents(body) },
            mapper = { it.message }
        )
    }

    override suspend fun getUserContacts(
        userId: Int,
        activeYN: String
    ): Result<PaginationResponse<Map<ContactCategory, Contact>>> {
        return getResult(
            apiCall = { service.getUserContacts(userId = userId, activeYN = activeYN) },
            mapper = { response ->
                val list = response.data.data.orEmpty()
                val mappedData = mapUserContactDataToCategoryContactMap(list)

                PaginationResponse(
                    currentPage = response.data.currentPage,
                    totalPages = response.data.totalPages,
                    data = mappedData
                )
            }
        )
    }

    override suspend fun addIncidentComment(
        comment: String,
        incidentId: Int,
        contactLinkId: String
    ): Result<String> {
        return getResult(
            apiCall = {
                service.addIncidentComment(
                    incidentId,
                    body = AddIncidentCommentRequest(
                        comment = comment,
                        contactLinkId = contactLinkId
                    )
                )
            },
            mapper = { it.message },
        )
    }

    private fun mapUserContactDataToCategoryContactMap(
        userContacts: List<UserContactData>
    ): Map<ContactCategory, Contact> {
        // First, build a map from apiName -> UserContactData
        val contactMapByApiName =
            userContacts.associateBy { it.refContactType?.trim()?.uppercase() }
        val filtered =
            ContactCategory.entries.filter { contactMapByApiName.keys.contains(it.apiName) }
        return filtered.associateWith { category ->
            val userContactData = contactMapByApiName[category.apiName]
            (userContactData?.contactList?.firstOrNull() ?: Contact()).copy(
                contactLinkId = userContactData?.usersList?.firstOrNull()?.contactLinkId
            )
        }
    }
}