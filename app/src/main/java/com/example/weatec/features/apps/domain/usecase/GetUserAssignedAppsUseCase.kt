package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.api.GetAppsRequest
import com.example.weatec.features.apps.domain.repository.AppsRepository


class GetUserAssignedAppsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppsRequest): Result<PaginationResponse<List<App>>> {
        return repository.getUserAssignedAppsList(params)
    }
}