package com.weatec.weatecportalv3.features.devices.domain.use_case

import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.weatec.weatecportalv3.features.devices.data.Device

class GetUserDevicesUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(userId: Int): Result<List<Device>> {
        return deviceRepository.getUserDevices(userId)
    }
}