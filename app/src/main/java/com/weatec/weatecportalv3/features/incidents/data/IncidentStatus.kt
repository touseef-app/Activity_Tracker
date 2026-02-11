package com.weatec.weatecportalv3.features.incidents.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class IncidentStatus(

    @SerializedName("status_id")
    val id: Int? = null,
    @SerializedName("ref_status_cd")
    val refStatusCd: String? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
) {
    val displayName: String
        get() = when(id) {
            2 -> "Awaiting Deacon"
            3 -> "Awaiting WMRC"
            4 -> "Close"
            6 -> "Awaiting Admin"
            9 -> "Awaiting User"
            10 -> "Needs Rule Adjust"
            else -> ""
        }
}

@Serializable
enum class ContactCategory(val displayName: String, val apiName: String) {
    PRIMARY("Primary*", "PRIMARY"),
    SECONDARY("Secondary", "SECONDARY"),
    HOME_DEACON("Home Deacon", "DEACON"),
    WMRC("WMRC", "WMRC"),
    WEATEC_DEACON("Weatec Deacon", "WEATEC_DEACON"),
    ALT_CONTACT("Bill Contacts", "ALT_CONTACT");

    companion object {
        fun fromDisplayName(displayName: String): ContactCategory? =
            values().find { it.displayName == displayName }

        fun requiredCategories(): List<ContactCategory> = listOf(PRIMARY)
    }
}