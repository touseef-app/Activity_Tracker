package com.example.weatec.features.usage_record.navigation

import com.example.weatec.features.usage_record.data.UsageRecord
import kotlinx.serialization.Serializable


@Serializable object UsageRecordGraph

@Serializable data class UsageRecordList(val filterDeviceName: String? = null, val filterDeviceId: Int? = null)

@Serializable object UsageRecordFilter

@Serializable data class UsageRecordDetails(val id: Int)