package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.core.data.EventCategory
import com.example.weatec.features.usage_record.domain.repository.EventsRepository


class GetEventCategoriesUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(eventId: Int): Result<List<EventCategory>> {
        return repository.getEventCategories(eventId)
    }
}