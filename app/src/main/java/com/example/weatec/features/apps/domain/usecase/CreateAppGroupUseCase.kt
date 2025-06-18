package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.apps.data.api.CreateAppGroupRequest
import com.example.weatec.features.contacts.domain.repository.AppsRepository


class CreateAppGroupUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(params: CreateAppGroupRequest): Result<NoData> {
        return repository.createAppGroup(params)
    }
}