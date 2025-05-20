package com.example.weatec.features.devices.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceType
import com.example.weatec.features.devices.data.DropdownItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface DeviceService {

    @POST(EndPoint.GET_FILTERED_DEVICES)
    suspend fun getFilteredDevices(
        @Body body: GetDevicesRequest
    ): Response<ApiResponse<PaginationResponse<List<Device>>>>

    @GET(EndPoint.GET_DEVICE_SOURCES)
    suspend fun getDeviceSources(): Response<ApiResponse<List<DropdownItem>>>

    @GET(EndPoint.GET_DEVICE_PLATFORMS)
    suspend fun getDevicePlatforms(): Response<ApiResponse<List<DropdownItem>>>

    @GET(EndPoint.GET_DEVICE_TYPES)
    suspend fun getDeviceTypes(): Response<ApiResponse<List<DeviceType>>>

    @GET(EndPoint.GET_DEVICE_DETAILS)
    suspend fun getDeviceDetails(@Path("device_id") deviceId: Int): Response<ApiResponse<List<Device>>>

    @GET(EndPoint.GET_ALL_DEVICES)
    suspend fun getAllDevices(): Response<ApiResponse<List<Device>>>

    @GET(EndPoint.GET_USER_DEVICES)
    suspend fun getUserDevices(@Path("user_id") userId: Int): Response<ApiResponse<List<GetUserDevicesResponse>>>

    companion object EndPoint {
        const val GET_FILTERED_DEVICES = "devices/filter"
        const val GET_DEVICE_SOURCES = "devices/get_device_sources"
        const val GET_DEVICE_PLATFORMS = "devices/get_platforms?activ_yn=Y"
        const val GET_DEVICE_TYPES = "device_types?activ_yn=Y&pagination=false"
        const val GET_DEVICE_DETAILS = "devices/{device_id}"
        const val GET_ALL_DEVICES =
            "devices?user_id=IS_NULL&pagination=false&select=devices.device_id,devices.name_tx"
        const val GET_USER_DEVICES =
            "users/get_user_devices/{user_id}?activ_yn=Y&pagination=false&select=devices.device_id,devices.name_tx"
    }
}