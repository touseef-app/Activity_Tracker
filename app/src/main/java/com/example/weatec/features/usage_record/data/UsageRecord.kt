package com.example.weatec.features.usage_record.data


enum class UserName {
    ADMIN, USER, WMRC, APP_REVIEW, INITIAL_REVIEW;
}

data class UsageRecord(
    val title: String = "",
    val score: String = "",
    val appName: String = "",
    val appPackageName: String = "",
    val type: String = "",
    val unScoreAble: String = "",
    val url: String = "",
    val userName: String = "",
    val createdAt: String = "",
    val device: String = "",
    val source: String = "EverAccountable",
    val installerSourceName: String = "com.google.android.apps.maps",
)

