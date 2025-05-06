package com.example.weatec.features.usage_record.data


enum class UserName {
    ADMIN, USER, WMRC, APP_REVIEW, INITIAL_REVIEW;
}

data class UsageRecord(
    val title: String? = null,
    val score: String? = null,
    val appName: String? = null,
    val appPackageName: String? = null,
    val type: String? = null,
    val unScoreAble: String? = null,
    val url: String? = null,
    val userName: String? = null,
    val createdAt: String? = null,
)

