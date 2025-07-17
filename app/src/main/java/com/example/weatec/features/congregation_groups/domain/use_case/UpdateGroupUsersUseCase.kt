package com.example.weatec.features.congregation_groups.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.congregation_groups.data.api.UpdateGroupUsersRequest
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository


class UpdateGroupUsersUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(params: UpdateGroupUsersRequest): Result<NoData> {
        return repository.updateGroupUsers(params)
    }
}