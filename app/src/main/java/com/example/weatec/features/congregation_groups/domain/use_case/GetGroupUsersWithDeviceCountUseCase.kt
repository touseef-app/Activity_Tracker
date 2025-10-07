package com.example.weatec.features.congregation_groups.domain.use_case

import com.example.weatec.core.data.api.User
import com.example.weatec.features.congregation_groups.data.GroupUser
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository


class GetGroupUsersWithDeviceCountUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(groupId: Int): Result<List<GroupUser>> {
        return repository.getGroupUsersWithDeviceCount(groupId)
    }
}