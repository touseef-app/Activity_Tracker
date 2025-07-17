package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.congregation_groups.data.WmrcGroupData
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetWmrcCongregationsUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(groupId: Int, userId: Int): Result<List<WmrcGroupData>> {
        return usersRepository.getCongregationType(groupId = groupId, userId = userId)
    }
}