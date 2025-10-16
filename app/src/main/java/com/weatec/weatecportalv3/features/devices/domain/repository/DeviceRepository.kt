package com.example.weatec.features.dashboard.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.api.GetDevicesRequest
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.core.data.DropdownItem

interface DeviceRepository {

    suspend fun getFilteredDevices(params: GetDevicesRequest):Result<PaginationResponse<List<Device>>>

    suspend fun getDeviceSources():Result<List<DropdownItem>>

    suspend fun getDevicePlatforms():Result<List<DropdownItem>>

    suspend fun getDeviceTypes():Result<List<DeviceType>>

    suspend fun getDeviceDetails(deviceId: Int):Result<List<Device>>

    suspend fun getUserDevices(userId: Int):Result<List<Device>>

    suspend fun getAllDevices():Result<List<Device>>

    suspend fun updateDeviceDetails(device: Device):Result<NoData>

    suspend fun unAssignDevice(deviceId: Int):Result<NoData>

    suspend fun deleteDevice(deviceId: Int):Result<NoData>

    suspend fun addDeviceToUser(userId: Int, deviceId: Int, categoryNumber: String):Result<String>
}