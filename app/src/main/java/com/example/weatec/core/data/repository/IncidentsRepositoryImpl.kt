package com.example.weatec.core.data.repository

import android.content.Context
import com.example.weatec.core.data.api.IncidentService
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.UserService
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.core.domain.repository.IncidentsRepository
import com.example.weatec.core.domain.repository.UserRepository
import com.example.weatec.features.dashboard.data.api.CommentData


class IncidentsRepositoryImpl(
    private val context: Context,
    private val incidentService: IncidentService
) : IncidentsRepository, BaseRepository(context = context) {

    override suspend fun getIncidentComments(page: Int, perPage: Int): Result<PaginationResponse<List<CommentData>>> {
        return getResult(
            apiCall =  { incidentService.getIncidentComments(page = page, perPage = perPage) },
            mapper = {
                it.data
            })
    }

}