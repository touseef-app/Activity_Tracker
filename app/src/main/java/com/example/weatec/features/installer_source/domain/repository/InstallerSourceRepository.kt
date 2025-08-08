package com.example.weatec.features.installer_source.domain.repository

import com.example.weatec.features.apps.data.InstallerSource

interface InstallerSourceRepository {

    suspend fun updateInstallerSource(request: InstallerSource): Result<String>

}