package com.weatec.weatecportalv3.features.devices.domain.use_case

import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.weatec.weatecportalv3.core.data.DropdownItem


class GetDevicePlatformsUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(): Result<List<DropdownItem>> {
        return deviceRepository.getDevicePlatforms()
    }
}