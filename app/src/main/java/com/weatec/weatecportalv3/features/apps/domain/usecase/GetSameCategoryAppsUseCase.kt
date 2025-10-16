package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class GetSameCategoryAppsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<List<App>> {
        return repository.getSameCategoryApps(appId)
    }
}