package com.weatec.weatecportalv3.features.roles.data.api

import com.google.gson.annotations.SerializedName


data class UpdatePermissionRequest(
    @SerializedName("role_id")
    val roleId: Int? = null,
    @SerializedName("permissions")
    val permissions: Map<String, Map<String, String>>? = null,
)