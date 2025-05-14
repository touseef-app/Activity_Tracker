package com.example.weatec.features.dashboard.data

import android.content.Context
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.dashboard.data.api.DashboardService
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow

class DashboardRepositoryImpl(
    private val context: Context,
    private val dashboardService: DashboardService
) : DashboardRepository, BaseRepository(context = context) {

    override suspend fun getIncidentStatusWise(): Flow<ApiResource<ApiResponse<List<StatusWiseIncident>>>> {
        return getResult { dashboardService.getIncidentStatusWise() }
    }
}