package com.weatec.weatecportalv3.features.incidents.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable
import kotlin.math.ceil

@Serializable
data class Incident(
    @SerializedName("incident_id")
    val incidentId: Int? = null,
    @SerializedName("incidentname_tx")
    val name: String? = null,
    @SerializedName("description_tx")
    private val _description: String? = null,
    @SerializedName("score_nr")
    private val _score: String? = null,
    @SerializedName("score_change_total")
    val scoreChangeTotal: String? = null,
    @SerializedName("ref_status_description_tx")
    val statusDescription: String? = null,
    @SerializedName("ref_level_cd")
    val refLevelCd: String? = null,
    @SerializedName("ref_level_display_cd")
    val refLevelDisplayCd: String? = null,
    @SerializedName("ref_status_cd")
    val status: String? = null,
    @SerializedName("user_name_tx")
    val userName: String? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("device_name_tx")
    val deviceName: String? = null,
    @SerializedName("devices_device_id")
    val deviceId: Int? = null,
    @SerializedName("device_category_type_nr")
    val deviceCategoryTypeNr: Int? = null,
    @SerializedName("device_cd")
    val deviceCD: String? = null,
    @SerializedName("wmrc_division")
    val wwmrcDivision: String? = null,
    @SerializedName("activ_yn")
    val activeYn: String? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
    @SerializedName("event_dt")
    val eventDate: String? = null,
    @SerializedName("image")
    val image: String? = null
) {
    val score: String?
        get() = if (_score != null) ceil(_score.toDouble()).toInt().toString() else null
    val description: String?
        get() = _description?.replace("\n", " ")
}