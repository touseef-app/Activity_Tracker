package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class GetAppsInGroupUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(groupId: String, order: String, page: Int, appName: String?): Result<PaginationResponse<List<App>>> {
        return repository.getAppsInGroup(groupId, order, page, appName = appName)
    }
}