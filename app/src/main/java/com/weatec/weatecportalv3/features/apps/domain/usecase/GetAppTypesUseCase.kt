package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetAppTypesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<AppType>> {
        return repository.getAppTypes()
    }
}