package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.api.UpdateAppGroupRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class UpdateAppGroupUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(groupId: Int, body: UpdateAppGroupRequest): Result<String> {
        return repository.updateAppGroup(groupId, body)
    }
}