package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.features.usage_record.data.api.GetEventsCountRequest
import com.example.weatec.features.usage_record.domain.repository.EventsRepository

class GetEventsCountUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(params: GetEventsCountRequest): Result<Int> {
        return repository.getEventsCount(params)
    }
}