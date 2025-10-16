package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.data.GroupUser
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository


class GetGroupUsersWithDeviceCountUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(groupId: Int): Result<List<GroupUser>> {
        return repository.getGroupUsersWithDeviceCount(groupId)
    }
}