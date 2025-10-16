package com.weatec.weatecportalv3.features.devices.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository


class UnAssignDeviceUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(deviceId: Int): Result<NoData> {
        return deviceRepository.unAssignDevice(deviceId)
    }
}