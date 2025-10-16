package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class GetWmrcCongregationsUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(groupId: Int, userId: Int): Result<List<WmrcGroupData>> {
        return usersRepository.getCongregationType(groupId = groupId, userId = userId)
    }
}