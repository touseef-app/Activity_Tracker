package com.weatec.weatecportalv3.features.installer_source.domain.repository

import com.weatec.weatecportalv3.features.apps.data.InstallerSource

interface InstallerSourceRepository {

    suspend fun updateInstallerSource(request: InstallerSource): Result<String>

}