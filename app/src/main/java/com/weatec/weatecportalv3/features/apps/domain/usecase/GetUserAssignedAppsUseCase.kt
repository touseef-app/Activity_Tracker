package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.api.GetAppsRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class GetUserAssignedAppsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppsRequest): Result<PaginationResponse<List<App>>> {
        return repository.getUserAssignedAppsList(params)
    }
}