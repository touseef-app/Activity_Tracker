package com.example.weatec.features.congregation_groups.domain.use_case

import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository

class GetAllCongregationGroupsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(): Result<List<CongregationGroup>> {
        return repository.getAllGroups()
    }
}