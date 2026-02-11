package com.weatec.weatecportalv3.features.contacts.data

import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.core.utils.formatPhoneNumber
import kotlinx.serialization.Serializable

@Serializable
data class ContactInfo(
    val contactId: Int = 0,
    val fullName: String = "",
    val companyName: String = "",
    val email: String = "",
    val alternateEmail: String = "",
    val address: String = "",
    val state: StateData = StateData(),
    val city: String = "",
    val zipCode: String = "",
    val phone: String = "",
    val cell: String = "",
)

fun ContactInfo.toContact(): Contact {
    return Contact(
        contactId = contactId,
        activeYN = "Y",
        address = address,
        cell = formatPhoneNumber(cell),
        city = city,
        companyName = companyName,
        email = email,
        alternateEmail = alternateEmail,
        name = fullName,
        phone = formatPhoneNumber(phone),
        state = state.abbreviation,
        zipCode = zipCode,
    )
}