package com.example.weatec.features.congregation_groups.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository


class UpdateGroupDetailsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(group: CongregationGroup): Result<NoData> {
        return repository.updateGroup(group)
    }
}