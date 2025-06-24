package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.data.api.GetAppEventsRequest
import com.example.weatec.features.usage_record.domain.repository.EventsRepository

class GetAppEventsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(params: GetAppEventsRequest): Result<List<Event>> {
        return repository.getAppEvents(params)
    }
}