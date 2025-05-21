package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.domain.repository.EventsRepository


class GetEventDetailsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(eventId: Int): Result<UsageRecord> {
        return repository.getEventDetails(eventId)
    }
}