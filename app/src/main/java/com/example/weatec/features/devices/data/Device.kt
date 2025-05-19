package com.example.weatec.features.devices.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName


data class Device(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("online_yn")
    private val _status: String = "",
    @SerializedName("subscription_name_tx")
    val subscription: String? = null,
    @SerializedName("device_type_name_tx")
    val type: String? = null,
    @SerializedName("activ_yn")
    val activeState: String? = null,
    @SerializedName("type_tx")
    val source: String? = null,
    @SerializedName("platform_tx")
    val platform: String? = null,
    @SerializedName("ever_accountable_version_tx")
    val eaVersion: String? = null,
    @SerializedName("os_version_tx")
    val osVersion: String? = null,
    @SerializedName("device_tx")
    val deviceTx: String? = null,
    @SerializedName("external_user_email")
    val email: String? = null,
    @SerializedName("note_tx")
    val notes: String? = null,
    @SerializedName("device_id")
    val deviceId: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
    @SerializedName("assigned_dt")
    val assignedDate: String? = null,
    @SerializedName("last_usage_dt")
    val lastUsageDate: String? = null,
    @SerializedName("last_incident_dt")
    val lastIncidentDate: String? = null,
    @SerializedName("user_name_tx")
    val userName: String? = null,
    @SerializedName("total_events_nr")
    val totalEvents: String? = null,
    @SerializedName("total_incidents_nr")
    val totalIncidents: String? = null,
    @SerializedName("subscription_reminder")
    private val _subscriptionReminder: Int? = null,
    @SerializedName("mdm_device_id")
    val mdmDeviceId: String? = null,
    @SerializedName("alarm_threshold_nr")
    val alarmThreshold: String? = null,
    @SerializedName("previous_alarm_threshold_nr")
    val prevAlarmThreshold: String? = null,
    @SerializedName("ignore_yn")
    val _ignoreNotes: String? = null,
) {
    val status: String
        get() = if (_status == "Y") "Online" else "Offline"

    val subscriptionReminder: Boolean
        get() = _subscriptionReminder == 1

    val ignoreNotes: Boolean
        get() = _ignoreNotes == "Y"

    companion object {
        fun dummy(): Device {
            return Device(
                name = "Name",
                _status = "Y",
                subscription = "Subscription",
                type = "Phone",
                activeState = "Active",
                platform = "Windows",
                deviceId = "123",
                notes = "Notes",
                source = "Ever Acctounatble"
            )
        }
    }
}