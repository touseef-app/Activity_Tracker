package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.data.api.GetInstallerSourcesRequest
import com.example.weatec.features.apps.domain.repository.AppsRepository


class GetInstallerSourcesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetInstallerSourcesRequest): Result<PaginationResponse<List<InstallerSource>>> {
        return repository.getInstallerSources(params)
    }
}