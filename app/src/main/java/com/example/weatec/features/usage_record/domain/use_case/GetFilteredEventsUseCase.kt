package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.data.api.GetEventsRequest
import com.example.weatec.features.usage_record.domain.repository.EventsRepository


class GetFilteredEventsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(params: GetEventsRequest): Result<PaginationResponse<List<Event>>> {
        return repository.getFilteredEvents(params)
    }
}