package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest

class GetCongregationGroupsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(body: GetCongregationGroupsRequest): Result<List<CongregationGroup>> {
        return repository.getGroupsFilter(body)
    }
}