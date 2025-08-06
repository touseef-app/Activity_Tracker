package com.example.weatec.features.congregation_groups.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository
import com.example.weatec.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.example.weatec.features.congregation_groups.data.api.GetUserGroupsRequest

class GetUserGroupsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(body: GetUserGroupsRequest): Result<PaginationResponse<List<CongregationGroup>>> {
        return repository.getUserGroups(body)
    }
}