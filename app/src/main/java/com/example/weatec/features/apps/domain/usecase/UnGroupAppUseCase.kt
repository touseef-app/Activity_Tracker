package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.apps.domain.repository.AppsRepository

class UnGroupAppUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<NoData> {
        return repository.ungroupApp(appId)
    }
}