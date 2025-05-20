package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.data.api.GetRecordsRequest
import com.example.weatec.features.usage_record.domain.repository.UsageRecordRepository



class GetFilterUsersUseCase(private val repository: UsageRecordRepository) {
    suspend operator fun invoke(): Result<List<User>> {
        return repository.getFilterUsers()
    }
}