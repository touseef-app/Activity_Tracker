package com.example.weatec.features.devices.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.Device

class UpdateDeviceUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(device: Device): Result<NoData> {
        return deviceRepository.updateDeviceDetails(device)
    }
}