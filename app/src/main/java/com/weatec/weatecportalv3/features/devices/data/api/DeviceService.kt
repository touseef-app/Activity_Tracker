package com.weatec.weatecportalv3.features.devices.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.core.data.DropdownItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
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

    @POST(EndPoint.UPDATE_DEVICE_DETAILS)
    suspend fun updateDeviceDetails(
        @Path("device_id") deviceId: Int,
        @Body body: Device
    ): Response<ApiResponse<NoData>>

    @PUT(EndPoint.UNASSIGN_DEVICE)
    suspend fun unAssignDevice(@Path("device_id") deviceId: Int): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.DELETE_DEVICE)
    suspend fun deleteDevice(@Path("device_id") deviceId: Int): Response<ApiResponse<NoData>>

    @PUT(EndPoint.ADD_DEVICE_TO_USER)
    suspend fun addDeviceToUser(
        @Path("user_id") userId: Int,
        @Body request: AddDeviceToUserRequest
    ): Response<ApiResponse<NoData>>

    companion object EndPoint {
        const val GET_FILTERED_DEVICES = "devices/filter"
        const val GET_DEVICE_SOURCES = "devices/get_device_sources"
        const val GET_DEVICE_PLATFORMS = "devices/get_platforms?activ_yn=Y"
        const val GET_DEVICE_TYPES = "device_types?activ_yn=Y&pagination=false"
        const val GET_DEVICE_DETAILS = "devices/{device_id}"
        const val GET_ALL_DEVICES =
            "devices?user_id=IS_NULL&pagination=false&select=devices.device_id,devices.name_tx"
        const val GET_USER_DEVICES =
            "users/get_user_devices/{user_id}?activ_yn=Y&pagination=false"//&select=devices.device_id,devices.name_tx"
        const val UPDATE_DEVICE_DETAILS = "devices/{device_id}"
        const val UNASSIGN_DEVICE = "devices/unassign_device/{device_id}"
        const val DELETE_DEVICE = "devices/{device_id}"
        const val ADD_DEVICE_TO_USER = "users/assign_device/{user_id}"
    }
}