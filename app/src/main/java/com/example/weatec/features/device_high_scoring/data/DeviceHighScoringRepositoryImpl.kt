package com.example.weatec.features.device_high_scoring.data

import android.content.Context
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.device_high_scoring.data.api.DeviceHighScoringService
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringResponse
import com.example.weatec.features.device_high_scoring.domain.repository.DeviceHighScoringRepository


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