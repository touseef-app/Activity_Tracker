package com.weatec.weatecportalv3.features.reports.data

import kotlinx.serialization.Serializable


@Serializable
data class CurrentUserReportData(
    val userId: Int? = null,
    val name: String? = null,
    val email: String? = null,
    val address: String? = null,
    val manualDeviceCount: Int? = null,
    val companyName: String? = null,
    val phone: String? = null,
    val userCongregation: String? = null,
    val deviceCount: Int? = null,
)