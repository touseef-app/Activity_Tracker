package com.example.weatec.features.dashboard.domain.repository

import com.example.weatec.features.dashboard.data.api.StatusWiseIncident

interface DashboardRepository {
    suspend fun getIncidentStatusWise(): Result<List<StatusWiseIncident>>

}