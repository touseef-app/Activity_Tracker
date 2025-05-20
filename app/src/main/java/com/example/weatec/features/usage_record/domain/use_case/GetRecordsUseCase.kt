package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.dashboard.domain.repository.DeviceRepository
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.api.GetDevicesRequest
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.data.api.GetRecordsRequest
import com.example.weatec.features.usage_record.domain.repository.UsageRecordRepository


class GetRecordsUseCase(private val repository: UsageRecordRepository) {
    suspend operator fun invoke(params: GetRecordsRequest): Result<PaginationResponse<List<UsageRecord>>> {
        return repository.getRecords(params)
    }
}