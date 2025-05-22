package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.features.usage_record.data.EventLog
import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.features.usage_record.domain.repository.EventsRepository

class GetEventLogsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(eventId: Int): Result<List<EventLog>> {
        return repository.getEventLogs(eventId)
    }
}