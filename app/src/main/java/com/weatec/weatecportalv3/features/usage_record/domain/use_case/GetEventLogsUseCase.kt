package com.weatec.weatecportalv3.features.usage_record.domain.use_case

import com.weatec.weatecportalv3.features.usage_record.data.EventLog
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository

class GetEventLogsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(eventId: Int): Result<List<EventLog>> {
        return repository.getEventLogs(eventId)
    }
}