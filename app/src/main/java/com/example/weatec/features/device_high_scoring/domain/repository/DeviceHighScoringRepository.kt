package com.example.weatec.features.device_high_scoring.domain.repository

import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringResponse

interface DeviceHighScoringRepository {

    suspend fun getDevicesHighScoringRecords(request: GetDevicesHighScoringRequest): Result<GetDevicesHighScoringResponse>

}