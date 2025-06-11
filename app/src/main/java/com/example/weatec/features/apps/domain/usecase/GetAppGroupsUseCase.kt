package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.api.GetAppGroupsRequest
import com.example.weatec.features.contacts.domain.repository.AppsRepository

class GetAppGroupsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppGroupsRequest): Result<PaginationResponse<List<AppGroup>>> {
        return repository.getAppGroups(params)
    }
}