package com.example.weatec.features.users.domain

import kotlinx.serialization.Serializable

@Serializable
enum class ContactCategory(val displayName: String, val apiName: String) {
    PRIMARY("Primary*", "PRIMARY"),
    SECONDARY("Secondary", "SECONDARY"),
    HOME_DEACON("Home Deacon", "DEACON"),
    WMRC("WMRC", "WMRC"),
    WEATEC_DEACON("Weatec Deacon", "WEATEC_DAECON"),
    ALT_CONTACT("Bill Contacts", "ALT_CONTACT");

    companion object {
        fun fromDisplayName(displayName: String): ContactCategory? =
            values().find { it.displayName == displayName }

        fun requiredCategories(): List<ContactCategory> = listOf(PRIMARY)
    }
}