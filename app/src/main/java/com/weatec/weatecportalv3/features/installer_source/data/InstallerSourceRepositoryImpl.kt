package com.weatec.weatecportalv3.features.installer_source.data

import android.content.Context
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.weatec.weatecportalv3.features.installer_source.data.api.InstallerSourceService
import com.weatec.weatecportalv3.features.installer_source.domain.repository.InstallerSourceRepository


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