package com.example.weatec.features.devices.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.api.UpdateDeviceDetailsRequest


class UnAssignDeviceUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(deviceId: Int): Result<NoData> {
        return deviceRepository.unAssignDevice(deviceId)
    }
}