package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.domain.repository.AppsRepository


class GetAppGroupDetailUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(groupId: Int): Result<List<AppGroup>> {
        return repository.getAppGroupDetail(groupId)
    }
}