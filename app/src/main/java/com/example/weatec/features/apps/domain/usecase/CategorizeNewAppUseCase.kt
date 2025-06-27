package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.domain.repository.AppsRepository

class CategorizeNewAppUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(app: App): Result<NoData> {
        return repository.categorizeNewApp(app)
    }
}