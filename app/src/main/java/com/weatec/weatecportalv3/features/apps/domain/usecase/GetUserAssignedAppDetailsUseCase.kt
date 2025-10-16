package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class GetUserAssignedAppDetailsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<App> {
        return repository.getUserAssignedAppDetails(appId)
    }
}