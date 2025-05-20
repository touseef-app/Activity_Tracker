package com.example.weatec.features.devices.domain.use_case

import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.core.data.api.PaginationResponse


class GetFilteredDevicesUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(params: GetDevicesRequest): Result<PaginationResponse<List<Device>>> {
        return deviceRepository.getFilteredDevices(params)
    }
}