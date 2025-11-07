package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class DeleteUserAssignedAppUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<String> {
        return repository.deleteUserAssignedApp(appId)
    }
}