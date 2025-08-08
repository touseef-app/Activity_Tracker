package com.example.weatec.features.installer_source.data

import android.content.Context
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.installer_source.data.api.InstallerSourceService
import com.example.weatec.features.installer_source.domain.repository.InstallerSourceRepository


class InstallerSourceRepositoryImpl(
    private val context: Context,
    private val service: InstallerSourceService
) : InstallerSourceRepository, BaseRepository(context = context) {

    override suspend fun updateInstallerSource(request: InstallerSource): Result<String> {
        return getResult(
            apiCall = { service.updateInstallerSource(sourceId = request.id ?: 0, request) },
            mapper = { it.message }
        )
    }

}