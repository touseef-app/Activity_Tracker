package com.example.weatec.core.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.dashboard.data.api.CommentData


interface IncidentsRepository {

    suspend fun getIncidentComments(page: Int, perPage: Int): Result<PaginationResponse<List<CommentData>>>

}