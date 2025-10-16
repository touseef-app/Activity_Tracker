package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.api.GetAppGuidelineCategoriesRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetAppGuidelineCategoriesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppGuidelineCategoriesRequest): Result<PaginationResponse<List<AppGuidelineCategory>>> {
        return repository.getGuidelineCategories(params)
    }
}