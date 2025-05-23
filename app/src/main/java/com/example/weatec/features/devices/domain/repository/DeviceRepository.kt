package com.example.weatec.features.dashboard.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.devices.data.DeviceType
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.data.api.UpdateDeviceDetailsRequest

interface DeviceRepository {

    suspend fun getFilteredDevices(params: GetDevicesRequest):Result<PaginationResponse<List<Device>>>

    suspend fun getDeviceSources():Result<List<DropdownItem>>

    suspend fun getDevicePlatforms():Result<List<DropdownItem>>

    suspend fun getDeviceTypes():Result<List<DeviceType>>

    suspend fun getDeviceDetails(deviceId: Int):Result<List<Device>>

    suspend fun getUserDevices(userId: Int):Result<List<Device>>

    suspend fun getAllDevices():Result<List<Device>>

    suspend fun updateDeviceDetails(deviceId: Int, params: UpdateDeviceDetailsRequest):Result<NoData>

    suspend fun unAssignDevice(deviceId: Int):Result<NoData>

    suspend fun deleteDevice(deviceId: Int):Result<NoData>
}