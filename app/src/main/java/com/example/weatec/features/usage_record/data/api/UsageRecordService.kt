package com.example.weatec.features.usage_record.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceType
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.data.api.DeviceService
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.features.usage_record.data.UsageRecord
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface UsageRecordService {

    @POST(EndPoint.GET_RECORDS)
    suspend fun getRecords(
        @Body body: GetRecordsRequest
    ): Response<ApiResponse<PaginationResponse<List<UsageRecord>>>>

    @GET(EndPoint.GET_FILTER_USERS)
    suspend fun getFilterUsers(): Response<ApiResponse<List<User>>>



    companion object EndPoint {
        const val GET_RECORDS = "events/filter"
        const val GET_FILTER_USERS = "users?pagination=false&role=true"
    }
}