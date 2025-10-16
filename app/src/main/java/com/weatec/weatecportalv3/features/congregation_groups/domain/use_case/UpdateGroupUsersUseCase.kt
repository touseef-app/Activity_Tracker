package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupUsersRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository


class UpdateGroupUsersUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(params: UpdateGroupUsersRequest): Result<NoData> {
        return repository.updateGroupUsers(params)
    }
}