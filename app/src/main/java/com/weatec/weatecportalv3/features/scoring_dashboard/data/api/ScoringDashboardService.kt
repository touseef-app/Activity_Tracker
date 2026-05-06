package com.weatec.weatecportalv3.features.scoring_dashboard.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardHorizonStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.DateWiseStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UpdateSyncTimeRequest
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UptimeInfo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Query

interface ScoringDashboardService {

    @GET(EndPoint.GET_TIME_STATS)
    suspend fun getTimeStats(@Query("timezone") timezone: String): Response<ApiResponse<ScoringDashboardStats>>

    @GET(EndPoint.GET_UP_TIME)
    suspend fun getUpTime(): Response<ApiResponse<UptimeInfo>>

    @GET(EndPoint.GET_DATEWISE_STATS)
    suspend fun getDateWiseStats(
        @Query("timezone") timezone: String,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String,
    ): Response<ApiResponse<DateWiseStats>>

    @GET(EndPoint.HORIZON_STATS)
    suspend fun getHorizonStats(): Response<ApiResponse<ScoringDashboardHorizonStats>>

    @PUT(EndPoint.UPDATE_SYNC_TIME)
    suspend fun updateSyncTime(@Body params: UpdateSyncTimeRequest): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val GET_TIME_STATS = "scoring_dashboard/get_time_stats"
        const val GET_UP_TIME = "scoring_dashboard/get_uptime"
        const val GET_DATEWISE_STATS = "scoring_dashboard/get_datewise_stats"
        const val UPDATE_SYNC_TIME = "scoring_dashboard/update_sync_time"
        const val HORIZON_STATS = "scoring_dashboard/horizon_stats"
    }
}