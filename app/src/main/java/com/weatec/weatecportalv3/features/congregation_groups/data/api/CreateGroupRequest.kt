package com.weatec.weatecportalv3.features.congregation_groups.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CreateGroupRequest(
    @SerializedName("activ_yn")
    val activeYN: String?,
    @SerializedName("name_tx")
    val name: String?,
    @SerializedName("ref_group_type_cd")
    val refGroupTypeCd: String?,
)