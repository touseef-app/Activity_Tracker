package com.example.weatec.features.congregation_groups.domain.use_case

import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository


class GetGroupDetailsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(groupId: Int): Result<CongregationGroup> {
        return repository.getGroupDetails(groupId)
    }
}