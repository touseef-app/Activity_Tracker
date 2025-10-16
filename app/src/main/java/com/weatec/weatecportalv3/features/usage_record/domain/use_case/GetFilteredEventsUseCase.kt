package com.weatec.weatecportalv3.features.usage_record.domain.use_case

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.api.GetEventsRequest
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository


class GetFilteredEventsUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(params: GetEventsRequest): Result<PaginationResponse<List<Event>>> {
        return repository.getFilteredEvents(params)
    }
}