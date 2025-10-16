package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository


class GetGroupDetailsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(groupId: Int): Result<CongregationGroup> {
        return repository.getGroupDetails(groupId)
    }
}