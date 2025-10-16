package com.weatec.weatecportalv3.features.usage_record.domain.use_case

import com.weatec.weatecportalv3.features.usage_record.data.EventCategory
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository


class GetEventCategoriesUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(eventId: Int): Result<List<EventCategory>> {
        return repository.getEventCategories(eventId)
    }
}