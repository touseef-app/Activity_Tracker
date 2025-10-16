package com.weatec.weatecportalv3.features.usage_record.domain.use_case

import com.weatec.weatecportalv3.features.usage_record.data.api.GetEventsCountRequest
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository

class GetEventsCountUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(params: GetEventsCountRequest): Result<Int> {
        return repository.getEventsCount(params)
    }
}