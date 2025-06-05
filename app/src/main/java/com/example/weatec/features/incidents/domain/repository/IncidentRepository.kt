package com.example.weatec.features.incidents.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.data.IncidentStatus
import com.example.weatec.features.incidents.data.PresetComment
import com.example.weatec.features.incidents.data.api.GetIncidentsRequest
import com.example.weatec.features.incidents.data.api.GetIncidentsResponse
import com.example.weatec.features.incidents.data.api.UpdatePresetCommentsOrderRequest

interface IncidentRepository {

    suspend fun getFilteredIncidents(params: GetIncidentsRequest):Result<GetIncidentsResponse>

    suspend fun getIncidentsStatus():Result<List<IncidentStatus>>

    suspend fun getIncidentDetails(incidentId: Int):Result<Incident>

    suspend fun getIncidentComments(incidentId: Int):Result<List<CommentData>>

    suspend fun getPresetComments():Result<List<PresetComment>>

    suspend fun getIncidentCommentsDashboard(page: Int, perPage: Int): Result<PaginationResponse<List<CommentData>>>

    suspend fun updatePresetComment(comment: PresetComment):Result<NoData>

    suspend fun deletePresetComment(comment: PresetComment):Result<NoData>

    suspend fun createPresetComment(comment: PresetComment):Result<NoData>

    suspend fun updatePresetCommentsOrder(params: UpdatePresetCommentsOrderRequest):Result<NoData>
}