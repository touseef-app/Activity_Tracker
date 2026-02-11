package com.weatec.weatecportalv3.features.devices.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Device(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("device_name_tx")
    val deviceName: String? = null,
    @SerializedName("online_yn")
    private val _status: String = "",
    @SerializedName("subscription_name_tx")
    val subscription: String? = null,
    @SerializedName("device_type_name_tx")
    internal val _deviceTypeName: String? = null,
    @SerializedName("device_type")
    val deviceType: DeviceType? = null,
    @SerializedName("activ_yn") internal val _activeState: String? = null,
    @SerializedName("type_tx")
    val source: String? = null,
    @SerializedName("platform_tx")
    val platform: String? = null,
    @SerializedName("copy_platform_tx")
    val copyPlatform: Int? = 0,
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
    val deviceId: Int? = null,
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
    @SerializedName("total_events_delete_nr")
    val totalEventsDelete: Int? = 0,
    @SerializedName("total_incidents_delete_nr")
    val totalIncidentsDelete: Int? = 0,
    @SerializedName("subscription_reminder")
    internal val _subscriptionReminder: Int? = null,
    @SerializedName("mdm_device_id")
    val mdmDeviceId: String? = null,
    @SerializedName("alarm_threshold_nr")
    val alarmThreshold: String? = null,
    @SerializedName("previous_alarm_threshold_nr")
    val prevAlarmThreshold: Int? = null,
    @SerializedName("ignore_yn")
    internal val _ignoreNotes: String? = null,
    @SerializedName("inactive_by_ea_nr")
    val inactiveByEaNr: Int? = 0,
    @SerializedName("is_last_offline_usage_dt_updated")
    val isLastOfflineUsageDateUpdated: Int? = 0,
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("mod_dt")
    val modifiedDate: String? = null,
    @SerializedName("creat_by")
    val createdBy: Int? = null,
    @SerializedName("mod_by")
    val modifiedBy: Int? = null,
    @SerializedName("external_user_id")
    val externalUserId: String? = null,
    @SerializedName("subscription")
    val subscriptionField: Subscription? = null,
    @SerializedName("category_type_nr")
    val categoryType: Int? = null,
    @SerializedName("last_offline_usage_dt")
    val lastOfflineUsageDate: String? = null,
    @SerializedName("device_serial_number")
    val serialNumber: String? = null,
    @SerializedName("subscription_tx")
    val subscriptionTx: String? = null,
    @SerializedName("device_reputation_nr")
    val deviceReputation: Double? = null,

    @SerializedName("_method")
    private val _method: String = "PUT",

    ) {
    val deviceTypeName: String?
        get() = deviceType?.name ?: _deviceTypeName

    val status: String
        get() = if (_status == "Y") "Online" else "Offline"

    val activeState: String
        get() = if (_activeState == "Y") "Active" else "InActive"

    val subscriptionReminder: Boolean
        get() = _subscriptionReminder == 1

    val ignoreNotes: Boolean
        get() = _ignoreNotes == "N"

    companion object {
        fun dummy(): Device {
            return Device(
                name = "Name",
                _status = "Y",
                subscription = "Subscription",
                _deviceTypeName = "Phone",
                _activeState = "Y",
                platform = "Windows",
                deviceId = 1,
                notes = "Notes",
                source = "Ever Acctounatble"
            )
        }
    }
}

//fun Device.toUpdateRequest(): Device {
//    return Device(
//        deviceId = deviceId,
//        deviceTx = deviceTx,
//        _activeState = _activeState,
//        alarmThreshold = alarmThreshold,
//        _ignoreNotes = _ignoreNotes,
//        totalEventsDelete = totalEventsDelete,
//        totalIncidentsDelete = totalIncidentsDelete,
//        _subscriptionReminder = _subscriptionReminder,
//        copyPlatform = copyPlatform,
//        categoryType = categoryType,
//        inactiveByEaNr = inactiveByEaNr,
//        isLastOfflineUsageDateUpdated = isLastOfflineUsageDateUpdated,
//        prevAlarmThreshold = prevAlarmThreshold,
//        mdmDeviceId = mdmDeviceId,
//        notes = notes
//    )
//}