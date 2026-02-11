package com.weatec.weatecportalv3.features.users.data

import kotlinx.serialization.Serializable

@Serializable
data class UserRules(
    val keyword: String = "parsec.app",
    val startTime: String = "10:00 AM",
    val endTime: String = "10:00 PM",
    val category: String = "Category",
    val type: String = "PERCENT",
    val userId: String = "5",
    val deviceId: String = "12",
    val groupId: String = "123",
    val points: String = "-40.0",
    val finalYN: String = "N",
) {

}