package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class GetAppGroupDetailUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(groupId: Int): Result<List<AppGroup>> {
        return repository.getAppGroupDetail(groupId)
    }
}