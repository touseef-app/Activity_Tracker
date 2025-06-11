package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.AppInfo
import com.example.weatec.features.apps.data.api.GetAppsRequest
import com.example.weatec.features.contacts.domain.repository.AppsRepository


class GetAppsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppsRequest): Result<PaginationResponse<List<AppInfo>>> {
        return repository.getAppsList(params)
    }
}