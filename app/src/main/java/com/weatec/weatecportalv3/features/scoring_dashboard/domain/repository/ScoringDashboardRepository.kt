package com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.scoring_dashboard.data.DateWiseStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UpdateSyncTimeRequest
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UptimeInfo
import retrofit2.Response
import retrofit2.http.Query

interface ScoringDashboardRepository {

    suspend fun getTimeStats(timezone: String): Result<ScoringDashboardStats>

    suspend fun getUpTime(): Result<UptimeInfo>

    suspend fun updateSyncTime(params: UpdateSyncTimeRequest): Result<NoData>

    suspend fun getDateWiseStats(
        timezone: String,
        startDate: String,
        endDate: String,
    ): Result<DateWiseStats>

}