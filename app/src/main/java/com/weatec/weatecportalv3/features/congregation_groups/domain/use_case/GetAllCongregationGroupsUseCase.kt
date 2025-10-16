package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository

class GetAllCongregationGroupsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(): Result<List<CongregationGroup>> {
        return repository.getAllGroups()
    }
}