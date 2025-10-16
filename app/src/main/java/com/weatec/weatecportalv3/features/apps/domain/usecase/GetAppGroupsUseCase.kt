package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.data.api.GetAppGroupsRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetAppGroupsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppGroupsRequest): Result<PaginationResponse<List<AppGroup>>> {
        return repository.getAppGroups(params)
    }
}