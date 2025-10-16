package com.weatec.weatecportalv3.features.usage_record.domain.use_case

import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository


class GetEventRulesUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(eventId: Int): Result<List<Rule>> {
        return repository.getEventRules(eventId)
    }
}