package com.example.weatec.features.usage_record.data

data class UsageRecordListFilters(
    val pageTitle: String = "",
    val scoreFrom: String = "",
    val to: String = "",
    val appName: String = "",
    val url: String = "",
    val userName: String = "",
    val deviceName: String = "",
    val source: String = "",
    val type: String = "",
    val startDate: String = "21-05-2025",
    val endDate: String = "21-05-2025",
)
