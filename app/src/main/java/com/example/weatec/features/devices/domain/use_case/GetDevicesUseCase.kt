package com.example.weatec.features.devices.domain.use_case

import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.domain.repository.AuthRepository
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.features.devices.data.api.PaginationResponse
import kotlinx.coroutines.flow.Flow



class GetDevicesUseCase(private val deviceRepository: DeviceRepository) {
    suspend operator fun invoke(params: GetDevicesRequest): Flow<ApiResource<ApiResponse<PaginationResponse<List<Device>>>>> {
        return deviceRepository.getAllDevices(params)
    }
}