package com.weatec.weatecportalv3.features.devices.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.weatec.weatecportalv3.features.devices.data.api.DeviceService
import com.weatec.weatecportalv3.features.devices.data.api.GetDevicesRequest
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.devices.data.api.AddDeviceToUserRequest


class DeviceRepositoryImpl(
    private val context: Context,
    private val deviceService: DeviceService
) : DeviceRepository, BaseRepository(context = context) {

    override suspend fun getFilteredDevices(params: GetDevicesRequest): Result<PaginationResponse<List<Device>>> {
        return getResult(
            apiCall = { deviceService.getFilteredDevices(params) },
            mapper = { it.data }
        )

    }

    override suspend fun getDeviceSources(): Result<List<DropdownItem>> {
        return getResult(
            apiCall = { deviceService.getDeviceSources() },
            mapper = { it.data }
        )
    }

    override suspend fun getDevicePlatforms(): Result<List<DropdownItem>> {
        return getResult(
            apiCall = { deviceService.getDevicePlatforms() },
            mapper = { it.data }
        )
    }

    override suspend fun getDeviceTypes(): Result<List<DeviceType>> {
        return getResult(
            apiCall = { deviceService.getDeviceTypes() },
            mapper = { it.data }
        )
    }

    override suspend fun getDeviceDetails(deviceId: Int): Result<List<Device>> {
        return getResult(
            apiCall = { deviceService.getDeviceDetails(deviceId) },
            mapper = { it.data }
        )
    }

    override suspend fun getUserDevices(userId: Int):Result<List<Device>> {
        return getResult(
            apiCall = { deviceService.getUserDevices(userId) },
            mapper = { it.data.first().devices }
        )
    }

    override suspend fun getAllDevices():Result<List<Device>> {
        return getResult(
            apiCall = { deviceService.getAllDevices() },
            mapper = { it.data }
        )
    }

    override suspend fun updateDeviceDetails(device: Device):Result<NoData> {
        return getResult(
            apiCall = { deviceService.updateDeviceDetails(device.deviceId ?: -1, device) },
            mapper = { it.data }
        )
    }

    override suspend fun unAssignDevice(deviceId: Int): Result<NoData> {
        return getResult(
            apiCall = { deviceService.unAssignDevice(deviceId) },
            mapper = { it.data }
        )
    }

    override suspend fun deleteDevice(deviceId: Int): Result<NoData> {
        return getResult(
            apiCall = { deviceService.deleteDevice(deviceId) },
            mapper = { it.data }
        )
    }

    override suspend fun addDeviceToUser(userId: Int, deviceId: Int, categoryNumber: String): Result<String> {
        return getResult(
            apiCall = {
                deviceService.addDeviceToUser(
                    userId = userId,
                    request = AddDeviceToUserRequest(
                        categoryTypeNr = categoryNumber,
                        deviceId = deviceId
                    )
                ) },
            mapper = { it.message }
        )
    }
}