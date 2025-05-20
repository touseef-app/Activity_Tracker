package com.example.weatec.features.devices.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.api.GetDevicesRequest


class GetAllDevicesUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(): Result<List<Device>> {
        return deviceRepository.getAllDevices()
    }
}