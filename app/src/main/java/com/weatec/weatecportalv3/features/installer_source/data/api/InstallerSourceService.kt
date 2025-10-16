package com.weatec.weatecportalv3.features.installer_source.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path


interface InstallerSourceService {

    @POST(UPDATE_INSTALLER_SOURCES)
    suspend fun updateInstallerSource(
        @Path("source_id") sourceId: Int,
        @Body body: InstallerSource
    ): Response<ApiResponse<NoData>>

    companion object EndPoint {
        const val UPDATE_INSTALLER_SOURCES = "installer_source/{source_id}"
    }
}