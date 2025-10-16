package com.weatec.weatecportalv3.features.device_high_scoring.domain.use_case

import com.weatec.weatecportalv3.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.weatec.weatecportalv3.features.device_high_scoring.data.api.GetDevicesHighScoringResponse
import com.weatec.weatecportalv3.features.device_high_scoring.domain.repository.DeviceHighScoringRepository

class GetDevicesHighScoringUseCase(private val repository: DeviceHighScoringRepository) {

    suspend operator fun invoke(request: GetDevicesHighScoringRequest): Result<GetDevicesHighScoringResponse> {
        return repository.getDevicesHighScoringRecords(request)
    }

}