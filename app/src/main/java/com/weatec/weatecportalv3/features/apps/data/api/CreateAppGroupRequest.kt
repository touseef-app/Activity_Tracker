package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CreateAppGroupRequest(
    @SerializedName("app_group_name_tx")
    val groupName: String? = null,
    @SerializedName("activ_yn")
    private val activ_yn: String? = "Y",
)