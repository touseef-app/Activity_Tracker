package com.example.weatec.features.devices.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.devices.data.Device
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST


interface DeviceService {

    @GET(Path.GET_ALL_DEVICES)
    suspend fun getAllDevices(): Response<ApiResponse<List<Device>>>

    private object Path {
        const val GET_ALL_DEVICES = "devices"
    }
}