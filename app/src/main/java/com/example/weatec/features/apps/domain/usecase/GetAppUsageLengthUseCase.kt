package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppUsage
import com.example.weatec.features.apps.data.api.GetAppUsageLengthRequest
import com.example.weatec.features.apps.data.api.GetAppsRequest
import com.example.weatec.features.apps.domain.repository.AppsRepository


class GetAppUsageLengthUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: GetAppUsageLengthRequest): Result<PaginationResponse<List<AppUsage>>> {
        return repository.getAppUsageLength(params)
    }
}