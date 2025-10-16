package com.weatec.weatecportalv3.features.congregation_groups.data.api

import com.google.gson.annotations.SerializedName


data class UpdateGroupUsersRequest(
    @SerializedName("data")
    val users: List<UpdateGroupUser>,
    @SerializedName("update_user_contact")
    val updateUserContact: Boolean = true,
)

data class UpdateGroupUser(
    @SerializedName("user_id")
    val userId: Int?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("group_id")
    val groupId: Int?,
)