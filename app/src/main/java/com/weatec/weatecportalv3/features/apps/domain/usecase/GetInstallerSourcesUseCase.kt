package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.weatec.weatecportalv3.features.apps.data.api.GetInstallerSourcesRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class GetInstallerSourcesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetInstallerSourcesRequest): Result<PaginationResponse<List<InstallerSource>>> {
        return repository.getInstallerSources(params)
    }
}