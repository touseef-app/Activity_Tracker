package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.data.GroupContact
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository


class GetGroupContactsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(groupId: Int): Result<List<GroupContact>> {
        return repository.getGroupContacts(groupId)
    }
}