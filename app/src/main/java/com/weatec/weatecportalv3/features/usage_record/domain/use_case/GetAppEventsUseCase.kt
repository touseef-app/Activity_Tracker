package com.weatec.weatecportalv3.features.usage_record.domain.use_case

import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.api.GetAppEventsRequest
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository

class GetAppEventsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(params: GetAppEventsRequest): Result<List<Event>> {
        return repository.getAppEvents(params)
    }
}