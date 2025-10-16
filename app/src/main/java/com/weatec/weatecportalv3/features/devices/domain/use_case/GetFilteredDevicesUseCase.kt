package com.weatec.weatecportalv3.features.devices.domain.use_case

import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.api.GetDevicesRequest
import com.weatec.weatecportalv3.core.data.api.PaginationResponse


class GetFilteredDevicesUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(params: GetDevicesRequest): Result<PaginationResponse<List<Device>>> {
        return deviceRepository.getFilteredDevices(params)
    }
}