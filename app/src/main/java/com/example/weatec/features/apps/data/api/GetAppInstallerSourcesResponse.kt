package com.example.weatec.features.apps.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.example.weatec.features.apps.data.InstallerSource
import com.google.gson.annotations.SerializedName

data class GetAppInstallerSourcesResponse(
    @SerializedName("installer_sources")
    val sources: List<InstallerSource>? = null,
    @SerializedName("id")
    val appID: String? = null,
)