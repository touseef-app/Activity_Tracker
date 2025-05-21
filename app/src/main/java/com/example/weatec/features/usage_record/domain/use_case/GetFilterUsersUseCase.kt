package com.example.weatec.features.usage_record.domain.use_case

import com.example.weatec.core.data.api.User
import com.example.weatec.features.usage_record.domain.repository.EventsRepository



class GetFilterUsersUseCase(private val repository: EventsRepository) {
    suspend operator fun invoke(): Result<List<User>> {
        return repository.getFilterUsers()
    }
}