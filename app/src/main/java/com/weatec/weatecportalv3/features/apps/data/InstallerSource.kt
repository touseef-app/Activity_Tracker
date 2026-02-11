package com.weatec.weatecportalv3.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class InstallerSource(
    @SerializedName("installer_source_id")
    val id: Int? = 0,
    @SerializedName("installer_package_name")
    val packageName: String? = null,
    @SerializedName("record_creat_dt")
    val createdDate: String? = null,
    @SerializedName("create_incident")
    val createIncident: String? = null,
    @SerializedName("_method")
    val method: String? = "PUT",
)