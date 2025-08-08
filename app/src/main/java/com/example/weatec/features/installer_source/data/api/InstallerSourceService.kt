package com.example.weatec.features.installer_source.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.apps.data.InstallerSource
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