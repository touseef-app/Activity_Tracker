package com.example.weatec.features.dashboard.domain.repository

import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.devices.data.Device
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {

    suspend fun getAllDevices():List<Device>
}