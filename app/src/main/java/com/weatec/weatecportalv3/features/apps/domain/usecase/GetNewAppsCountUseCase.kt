package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetNewAppsCountUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<Int> {
        return repository.getNewAppsCount()
    }
}