package com.weatec.weatecportalv3.features.congregation_groups.data.api

import com.google.gson.annotations.SerializedName


data class UpdateGroupUsersRequest(
    @SerializedName("contact_types")
    val contactTypes: String?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("group_id")
    val groupId: Int?,
    @SerializedName("user_id")
    val userId: String?,
)

data class UpdateGroupUser(
    @SerializedName("user_id")
    val userId: Int?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("group_id")
    val groupId: Int?,
)