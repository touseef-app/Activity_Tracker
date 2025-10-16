package com.weatec.weatecportalv3.features.device_high_scoring.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query


interface DeviceHighScoringService {

    @GET(GET_DEVICES_HIGH_SCORING)
    suspend fun getDevicesHighScoringRecords(
        @Query("per_page") perPage: Int,
        @Query("page") page: Int,
        @Query("start_dt") startDate: String,
    ): Response<ApiResponse<GetDevicesHighScoringResponse>>

    companion object EndPoint {
        const val GET_DEVICES_HIGH_SCORING = "devices_high_scoring/get_records"
    }
}