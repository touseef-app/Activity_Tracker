package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.api.GetAppTrackViewUrlRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetAppTrackViewUrlUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int, params: GetAppTrackViewUrlRequest): Result<String?> {
        return repository.getAppTrackViewUrl(appId, params)
    }
}