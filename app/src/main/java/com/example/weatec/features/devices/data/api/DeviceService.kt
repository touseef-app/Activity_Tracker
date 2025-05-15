package com.example.weatec.features.devices.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DropdownItem
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.QueryMap


interface DeviceService {

    @GET(EndPoint.GET_ALL_DEVICES)
    suspend fun getAllDevices(
        @QueryMap options: Map<String, String>
    ): Response<ApiResponse<PaginationResponse<List<Device>>>>

    @GET(EndPoint.GET_DEVICE_SOURCES)
    suspend fun getDeviceSources(): Response<ApiResponse<List<DropdownItem>>>

    @GET(EndPoint.GET_DEVICE_PLATFORMS)
    suspend fun getDevicePlatforms(): Response<ApiResponse<List<DropdownItem>>>

    companion object EndPoint {
        const val GET_ALL_DEVICES = "devices"
        const val GET_DEVICE_SOURCES = "devices/get_device_sources"
        const val GET_DEVICE_PLATFORMS = "devices/get_platforms"
    }
}