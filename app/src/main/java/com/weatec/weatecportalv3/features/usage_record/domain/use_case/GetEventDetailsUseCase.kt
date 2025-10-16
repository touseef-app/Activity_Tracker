package com.weatec.weatecportalv3.features.usage_record.domain.use_case

import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository


class GetEventDetailsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(eventId: Int): Result<Event> {
        return repository.getEventDetails(eventId)
    }
}