package com.example.weatec.features.devices.domain.use_case

import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.Device

class AddDeviceToUserUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(userId: Int, deviceId: Int, categoryNumber: String): Result<String> {
        return deviceRepository.addDeviceToUser(
            userId = userId,
            deviceId = deviceId,
            categoryNumber = categoryNumber
        )
    }
}