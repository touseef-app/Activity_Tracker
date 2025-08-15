package com.example.weatec.features.device_high_scoring.domain.use_case

import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringResponse
import com.example.weatec.features.device_high_scoring.domain.repository.DeviceHighScoringRepository

class GetDevicesHighScoringUseCase(private val repository: DeviceHighScoringRepository) {

    suspend operator fun invoke(request: GetDevicesHighScoringRequest): Result<GetDevicesHighScoringResponse> {
        return repository.getDevicesHighScoringRecords(request)
    }

}