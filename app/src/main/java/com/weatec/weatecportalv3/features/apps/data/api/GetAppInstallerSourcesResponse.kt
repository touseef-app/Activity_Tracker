package com.weatec.weatecportalv3.features.apps.data.api

import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetAppInstallerSourcesResponse(
    @SerializedName("installer_sources")
    val sources: List<InstallerSource>? = null,
    @SerializedName("id")
    val appID: String? = null,
)