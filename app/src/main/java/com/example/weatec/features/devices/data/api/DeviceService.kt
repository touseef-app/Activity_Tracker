package com.example.weatec.features.devices.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceSource
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.QueryMap


interface DeviceService {

    @GET(EndPoint.GET_ALL_DEVICES)
    suspend fun getAllDevices(
        @QueryMap options: Map<String, String>
    ): Response<ApiResponse<PaginationResponse<List<Device>>>>

    @GET(EndPoint.GET_DEVICE_SOURCES)
    suspend fun getDeviceSources(): Response<ApiResponse<List<DeviceSource>>>

    companion object EndPoint {
        const val GET_ALL_DEVICES = "devices"
        const val GET_DEVICE_SOURCES = "devices/get_device_sources"
    }
}