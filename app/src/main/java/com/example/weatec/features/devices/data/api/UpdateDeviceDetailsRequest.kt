package com.example.weatec.features.devices.data.api

import com.google.gson.annotations.SerializedName

data class UpdateDeviceDetailsRequest(
    @SerializedName("device_tx")
    val deviceTx: String? = null,
    @SerializedName("activ_yn")
    val activeState: String? = null,
    @SerializedName("alarm_threshold_nr")
    val alarmThreshold: String? = null,
    @SerializedName("ignore_yn")
    val ignoreNotes: String? = null,
    @SerializedName("total_events_delete_nr")
    val totalEventsDelete: Int? = 0,
    @SerializedName("total_incidents_delete_nr")
    val totalIncidentsDelete: Int? = 0,
    @SerializedName("subscription_reminder")
    private val subscriptionReminder: Int? = null,
    @SerializedName("copy_platform_tx")
    val copyPlatform: Int? = 0,
    @SerializedName("category_type_nr")
    val categoryType: Int? = 0,
    @SerializedName("inactive_by_ea_nr")
    val inactiveByEaNr: Int? = 0,
    @SerializedName("is_last_offline_usage_dt_updated")
    val isLastOfflineUsageDateUpdated: Int? = 0,
    @SerializedName("previous_alarm_threshold_nr")
    val prevAlarmThreshold: Int? = null,
    @SerializedName("mdm_device_id")
    val mdmDeviceId: String? = null,
    @SerializedName("note_tx")
    val notes: String? = null,
    @SerializedName("_method")
    private val _method: String = "PUT",
)