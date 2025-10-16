package com.weatec.weatecportalv3.features.device_high_scoring.data

import android.content.Context
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.device_high_scoring.data.api.DeviceHighScoringService
import com.weatec.weatecportalv3.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.weatec.weatecportalv3.features.device_high_scoring.data.api.GetDevicesHighScoringResponse
import com.weatec.weatecportalv3.features.device_high_scoring.domain.repository.DeviceHighScoringRepository


class DeviceHighScoringRepositoryImpl(
    private val context: Context,
    private val service: DeviceHighScoringService
) : DeviceHighScoringRepository, BaseRepository(context = context) {

    override suspend fun getDevicesHighScoringRecords(request: GetDevicesHighScoringRequest): Result<GetDevicesHighScoringResponse> {
        return getResult(
            apiCall = {
                service.getDevicesHighScoringRecords(
                    perPage = request.perPage,
                    page = request.currentPage,
                    startDate = request.startDate ?: ""
                )
            },
            mapper = { it.data }
        )
    }

}