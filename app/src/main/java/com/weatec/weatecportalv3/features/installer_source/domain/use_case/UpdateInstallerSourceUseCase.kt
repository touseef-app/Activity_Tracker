package com.weatec.weatecportalv3.features.installer_source.domain.use_case

import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.weatec.weatecportalv3.features.installer_source.domain.repository.InstallerSourceRepository

class UpdateInstallerSourceUseCase(private val repository: InstallerSourceRepository) {

    suspend operator fun invoke(request: InstallerSource): Result<String> {
        return repository.updateInstallerSource(request)
    }

}