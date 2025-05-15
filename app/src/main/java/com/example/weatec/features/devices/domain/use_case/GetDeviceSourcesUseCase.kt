package com.example.weatec.features.devices.domain.use_case

import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.DropdownItem


class GetDeviceSourcesUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(): Result<List<DropdownItem>> {
        return deviceRepository.getDeviceSources()
    }
}