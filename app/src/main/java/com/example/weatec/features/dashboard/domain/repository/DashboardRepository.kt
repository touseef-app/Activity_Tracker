package com.example.weatec.features.dashboard.domain.repository

import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    suspend fun getIncidentStatusWise(): Flow<ApiResource<ApiResponse<List<StatusWiseIncident>>>>

}