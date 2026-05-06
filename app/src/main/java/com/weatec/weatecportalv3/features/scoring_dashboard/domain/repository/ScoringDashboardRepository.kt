package com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardHorizonStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.DateWiseStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UpdateSyncTimeRequest
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UptimeInfo

interface ScoringDashboardRepository {

    suspend fun getTimeStats(timezone: String): Result<ScoringDashboardStats>

    suspend fun getUpTime(): Result<UptimeInfo>

    suspend fun updateSyncTime(params: UpdateSyncTimeRequest): Result<NoData>

    suspend fun getDateWiseStats(
        timezone: String,
        startDate: String,
        endDate: String,
    ): Result<DateWiseStats>

    suspend fun getHorizonStats(): Result<ScoringDashboardHorizonStats>

}