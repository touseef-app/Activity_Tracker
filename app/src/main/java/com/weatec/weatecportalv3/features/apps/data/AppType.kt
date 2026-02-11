package com.weatec.weatecportalv3.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AppType(
    @SerializedName("app_type_id")
    val appTypeId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
    @SerializedName("creat_by")
    val createdBy: Int? = null,
    @SerializedName("mod_dt")
    val modifiedDate: String? = null,
    @SerializedName("mod_by")
    val modifiedBy: Int? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null
)

