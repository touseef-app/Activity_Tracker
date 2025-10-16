package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetAppInstallerSourcesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int): Result<List<InstallerSource>> {
        return repository.getAppInstallerSources(appId)
    }
}