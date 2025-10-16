package com.weatec.weatecportalv3.features.devices.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.weatec.weatecportalv3.features.devices.data.Device

class UpdateDeviceUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(device: Device): Result<NoData> {
        return deviceRepository.updateDeviceDetails(device)
    }
}