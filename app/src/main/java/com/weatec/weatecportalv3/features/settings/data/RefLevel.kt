package com.weatec.weatecportalv3.features.settings.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class RefLevel(
    @SerializedName("level_cd")
    val levelCd: String? = null,
    @SerializedName("level_display_cd")
    val levelDisplayCd: String? = null,
    @SerializedName("start_value_nr")
    val startValue: String? = null,
    @SerializedName("end_value_nr")
    val endValue: String? = null,
    @SerializedName("create_incident_yn")
    val createIncidentYN: String? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("ref_level_flag_url")
    val levelFlag: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,

    @SerializedName("_method")
    private val _method: String? = "PUT",
)