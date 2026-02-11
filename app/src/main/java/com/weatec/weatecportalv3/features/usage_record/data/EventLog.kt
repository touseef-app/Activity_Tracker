package com.weatec.weatecportalv3.features.usage_record.data

import kotlinx.serialization.Serializable

@Serializable
data class EventLog(
    val description: String? = "Description",
    val reference: String? = "Reference",
    val action: String? = "Action",
    val source: String? = "Source",
    val createdDate: String? = "22-03-2025 11:59 PM"
) {
}