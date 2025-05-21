package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.data.api.GetRecordsRequest
import com.example.weatec.features.usage_record.domain.repository.EventsRepository


class GetFilteredEventsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(params: GetRecordsRequest): Result<PaginationResponse<List<UsageRecord>>> {
        return repository.getFilteredEvents(params)
    }
}