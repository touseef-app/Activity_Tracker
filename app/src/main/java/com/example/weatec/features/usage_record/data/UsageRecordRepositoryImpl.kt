package com.example.weatec.features.usage_record.data

import android.content.Context
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.usage_record.data.api.GetRecordsRequest
import com.example.weatec.features.usage_record.data.api.UsageRecordService
import com.example.weatec.features.usage_record.domain.repository.UsageRecordRepository


class UsageRecordRepositoryImpl(
    private val context: Context,
    private val service: UsageRecordService
) : UsageRecordRepository, BaseRepository(context = context) {

    override suspend fun getRecords(params: GetRecordsRequest): Result<PaginationResponse<List<UsageRecord>>> {
        return getResult(
            apiCall = { service.getRecords(params) },
            mapper = { it.data }
        )
    }

    override suspend fun getFilterUsers(): Result<List<User>> {
        return getResult(
            apiCall = { service.getFilterUsers() },
            mapper = { it.data }
        )
    }
}