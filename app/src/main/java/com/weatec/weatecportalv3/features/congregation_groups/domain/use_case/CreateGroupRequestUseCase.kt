package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.congregation_groups.data.api.CreateGroupRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository


class CreateGroupRequestUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(body: CreateGroupRequest): Result<NoData> {
        return repository.createGroup(body)
    }
}