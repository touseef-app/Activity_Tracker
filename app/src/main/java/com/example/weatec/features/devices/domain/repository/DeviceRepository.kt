package com.example.weatec.features.dashboard.domain.repository

import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.devices.data.DeviceType
import com.example.weatec.features.devices.data.DropdownItem

interface DeviceRepository {

    suspend fun getFilteredDevices(params: GetDevicesRequest):Result<PaginationResponse<List<Device>>>

    suspend fun getDeviceSources():Result<List<DropdownItem>>

    suspend fun getDevicePlatforms():Result<List<DropdownItem>>

    suspend fun getDeviceTypes():Result<List<DeviceType>>

    suspend fun getDeviceDetails(deviceId: Int):Result<List<Device>>

    suspend fun getUserDevices(userId: Int):Result<List<Device>>

    suspend fun getAllDevices():Result<List<Device>>
}