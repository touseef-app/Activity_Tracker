package com.example.weatec.features.devices.domain.use_case

import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.Device


class GetDeviceDetailsUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(deviceId: String): Result<List<Device>> {
        return deviceRepository.getDeviceDetails(deviceId)
    }
}