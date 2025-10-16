package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class UnGroupAppUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<NoData> {
        return repository.ungroupApp(appId)
    }
}