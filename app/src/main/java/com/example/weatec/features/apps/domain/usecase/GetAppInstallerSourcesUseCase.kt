package com.example.weatec.features.apps.domain.usecase

import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.domain.repository.AppsRepository

class GetAppInstallerSourcesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<List<InstallerSource>> {
        return repository.getAppInstallerSources(appId)
    }
}