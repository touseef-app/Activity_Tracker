package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.domain.repository.AppsRepository

class GetAllAppGroupsUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<AppGroup>> {
        return repository.getAllAppGroups()
    }
}