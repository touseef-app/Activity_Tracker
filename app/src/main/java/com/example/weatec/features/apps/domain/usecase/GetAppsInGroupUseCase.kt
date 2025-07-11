package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.domain.repository.AppsRepository


class GetAppsInGroupUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(groupId: String, order: String, page: Int, appName: String?): Result<PaginationResponse<List<App>>> {
        return repository.getAppsInGroup(groupId, order, page, appName = appName)
    }
}