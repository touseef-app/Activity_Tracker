package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.AppType
import com.example.weatec.features.apps.domain.repository.AppsRepository

class GetAppTypesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<AppType>> {
        return repository.getAppTypes()
    }
}