package com.weatec.weatecportalv3.features.congregation_groups.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 21/05/2025
 */
@Serializable
data class WmrcGroupData(
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("group_id")
    val groupId: Int? = null,
    @SerializedName("group_linking")
    val groupLinking: GroupLink? = null,
)

@Serializable
data class GroupLink(
    @SerializedName("group_contact_w_m_r_c")
    val groupContactWmrc: LinkDetail? = null,
)

@Serializable
data class LinkDetail(
    @SerializedName("group_link_id")
    val groupLinkId: Int? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("selected_type")
    val selectedType: String? = null,
)