package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class CategorizeNewAppUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(app: App): Result<NoData> {
        return repository.categorizeNewApp(app)
    }
}