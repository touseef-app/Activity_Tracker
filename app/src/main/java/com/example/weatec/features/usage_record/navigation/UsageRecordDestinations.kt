package com.example.weatec.features.usage_record.navigation

import com.example.weatec.features.usage_record.data.UsageRecord
import kotlinx.serialization.Serializable


@Serializable object UsageRecordGraph

@Serializable object UsageRecordList

@Serializable object UsageRecordFilter

@Serializable data class UsageRecordDetails(/*val id: Int*/ val record: String)