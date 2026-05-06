package com.weatec.weatecportalv3.features.scoring_dashboard.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.scoring_dashboard.data.api.ScoringDashboardService
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository.ScoringDashboardRepository


class ScoringDashboardRepositoryImpl(
    private val context: Context,
    private val service: ScoringDashboardService
) : ScoringDashboardRepository, BaseRepository(context = context) {

    override suspend fun updateSyncTime(params: UpdateSyncTimeRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updateSyncTime(params) },
            mapper = { it.data }
        )
    }

    override suspend fun getTimeStats(timezone: String): Result<ScoringDashboardStats> {
        return getResult(
            apiCall = { service.getTimeStats(timezone) },
            mapper = { it.data }
        )
    }

    override suspend fun getUpTime(): Result<UptimeInfo> {
        return getResult(
            apiCall = { service.getUpTime() },
            mapper = { it.data }
        )
    }

    override suspend fun getDateWiseStats(
        timezone: String,
        startDate: String,
        endDate: String,
    ): Result<DateWiseStats> {
        return getResult(
            apiCall = { service.getDateWiseStats(timezone, startDate, endDate) },
            mapper = { it.data }
        )
    }

    override suspend fun getHorizonStats(): Result<ScoringDashboardHorizonStats> {
        return getResult(
            apiCall = { service.getHorizonStats() },
            mapper = { it.data }
        )
    }

}