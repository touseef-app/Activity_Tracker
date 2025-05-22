package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.features.usage_record.domain.repository.EventsRepository


class GetEventRulesUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(eventId: Int): Result<List<EventRule>> {
        return repository.getEventRules(eventId)
    }
}