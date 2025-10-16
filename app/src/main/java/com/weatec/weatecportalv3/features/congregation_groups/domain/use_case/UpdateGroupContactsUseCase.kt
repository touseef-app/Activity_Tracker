package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupContactsRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository


class UpdateGroupContactsUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(params: UpdateGroupContactsRequest): Result<NoData> {
        return repository.updateGroupContacts(params)
    }
}