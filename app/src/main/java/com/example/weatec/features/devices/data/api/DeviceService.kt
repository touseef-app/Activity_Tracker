package com.example.weatec.features.devices.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.devices.data.Device
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.QueryMap


interface DeviceService {

    @GET(Path.GET_ALL_DEVICES)
    suspend fun getAllDevices(
        @QueryMap options: Map<String, String>
    ): Response<ApiResponse<PaginationResponse<List<Device>>>>

    companion object Path {
        const val GET_ALL_DEVICES = "devices"
    }
}