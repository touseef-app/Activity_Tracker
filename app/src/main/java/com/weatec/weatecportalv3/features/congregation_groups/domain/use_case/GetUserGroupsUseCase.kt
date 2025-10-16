package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetUserGroupsRequest

class GetUserGroupsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(body: GetUserGroupsRequest): Result<PaginationResponse<List<CongregationGroup>>> {
        return repository.getUserGroups(body)
    }
}