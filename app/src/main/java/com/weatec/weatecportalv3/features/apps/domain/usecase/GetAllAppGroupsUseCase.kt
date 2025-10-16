package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetAllAppGroupsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<AppGroup>> {
        return repository.getAllAppGroups()
    }
}