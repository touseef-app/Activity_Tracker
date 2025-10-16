package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.apps.data.api.CreateAppGroupRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class CreateAppGroupUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: CreateAppGroupRequest): Result<NoData> {
        return repository.createAppGroup(params)
    }
}