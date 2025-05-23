package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.api.GroupFilterData
import com.example.weatec.features.users.data.api.GroupFilterRequest
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetGroupFilterUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(body: GroupFilterRequest): Result<List<GroupFilterData>> {
        return usersRepository.getGroupsFilter(body)
    }
}