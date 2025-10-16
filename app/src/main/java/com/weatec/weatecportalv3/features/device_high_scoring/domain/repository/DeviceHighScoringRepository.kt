package com.weatec.weatecportalv3.features.device_high_scoring.domain.repository

import com.weatec.weatecportalv3.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.weatec.weatecportalv3.features.device_high_scoring.data.api.GetDevicesHighScoringResponse

interface DeviceHighScoringRepository {

    suspend fun getDevicesHighScoringRecords(request: GetDevicesHighScoringRequest): Result<GetDevicesHighScoringResponse>

}