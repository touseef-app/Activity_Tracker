package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.AppUsage
import com.weatec.weatecportalv3.features.apps.data.api.GetAppUsageLengthRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class GetAppUsageLengthUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppUsageLengthRequest): Result<PaginationResponse<List<AppUsage>>> {
        return repository.getAppUsageLength(params)
    }
}