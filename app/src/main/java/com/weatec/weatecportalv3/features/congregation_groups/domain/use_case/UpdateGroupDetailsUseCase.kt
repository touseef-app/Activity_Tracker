package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository


class UpdateGroupDetailsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(group: CongregationGroup): Result<NoData> {
        return repository.updateGroup(group)
    }
}