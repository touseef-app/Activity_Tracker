package com.example.weatec.features.users.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 21/05/2025
 */
data class GroupFilterData(
    @SerializedName("group_id")
    val groupId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("ref_group_type_cd")
    val refGroupTypeCd: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
)