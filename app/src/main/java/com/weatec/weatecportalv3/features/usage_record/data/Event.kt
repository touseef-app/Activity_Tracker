package com.weatec.weatecportalv3.features.usage_record.data

import com.weatec.weatecportalv3.features.apps.data.App
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable
import kotlin.math.ceil

@Serializable
data class Event(
    @SerializedName("event_id")
    val eventId: Int? = null,
    @SerializedName("title_tx")
    private val _title: String? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("score_nr")
    private val _score: String? = null,
    @SerializedName("type_cd")
    val type: String? = null,
    @SerializedName("url_tx")
    val url: String? = null,
    @SerializedName("user_name_tx")
    val userName: String? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
    @SerializedName("event_dt")
    val eventDate: String? = null,
    @SerializedName("device_name_tx")
    val device: String? = null,
    @SerializedName("device_id")
    val deviceId: String? = null,
    @SerializedName("app_title_tx")
    val appTitle: String? = null,
    @SerializedName("device_internal_id")
    val deviceIdInternal: Int? = null,
    @SerializedName("incident_id")
    val incidentId: Int? = null,
    @SerializedName("source_cd")
    val source: String? = null,
    @SerializedName("extra")
    val extra: App? = null,
    @SerializedName("event_category_event_id")
    val eventCategoryEventId: Int? = null,
    @SerializedName("event_rules_event_id")
    val eventRulesEventId: Int? = null,
) {
    val unScoreAble: String
        get() = if (_title?.contains("Unscorable") == true) "true" else "false"
    val score: String?
        get() = if (_score != null) ceil(_score.toDouble()).toInt().toString() else null
    val title: String?
        get() = _title?.replace("\n", " ")
}
