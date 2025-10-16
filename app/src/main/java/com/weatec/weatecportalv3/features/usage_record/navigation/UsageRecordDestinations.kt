package com.weatec.weatecportalv3.features.usage_record.navigation

import kotlinx.serialization.Serializable


@Serializable object UsageRecordGraph

@Serializable data class UsageRecordList(val filterDeviceName: String? = null, val filterDeviceId: Int? = null)

@Serializable object UsageRecordFilter

@Serializable data class UsageRecordDetails(val id: Int)