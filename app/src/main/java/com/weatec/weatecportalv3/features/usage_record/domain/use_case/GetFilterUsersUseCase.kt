package com.weatec.weatecportalv3.features.usage_record.domain.use_case

import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.usage_record.domain.repository.EventsRepository


class GetFilterUsersUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(selectFields: String? = null): Result<List<User>> {
        return repository.getFilterUsers(selectFields)
    }
}