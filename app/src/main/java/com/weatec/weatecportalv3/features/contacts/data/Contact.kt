package com.weatec.weatecportalv3.features.contacts.data

import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.core.utils.unformatPhoneNumber
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Contact(
    @SerializedName("contact_id")
    val contactId: Int = 0,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("company_tx")
    val companyName: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("email2_tx")
    val alternateEmail: String? = null,
    @SerializedName("address_tx")
    val address: String? = null,
    @SerializedName("cell_tx")
    val cell: String? = null,
    @SerializedName("phone_tx")
    val phone: String? = null,
    @SerializedName("city_tx")
    val city: String? = null,
    @SerializedName("state_tx")
    val state: String? = null,
    @SerializedName("zip_tx")
    val zipCode: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
    @SerializedName("ref_contact_type_cd")
    val refContactTypeCd: String? = null,

    @SerializedName("_method")
    private val _method: String? = null,
    @SerializedName("enable_sms_nr")
    val enableSmsNr: Int = 0,
    @SerializedName("sms_alert_yn")
    val smsAlertYN: String? = null,
    @SerializedName("contact_link_id")
    val contactLinkId: Int? = null,

    ) {

    val fullAddress: String
        get() = listOf<String?>(
            address,
            city,
            listOf<String?>(state, zipCode).filter { it != null }.joinToString(", ")
        ).filter { it != null }.joinToString("\n")

}

fun Contact.toContactInfo(): ContactInfo {
    return ContactInfo(
        contactId = contactId,
        fullName = name ?: "",
        companyName = companyName ?: "",
        email = email ?: "",
        alternateEmail = alternateEmail ?: "",
        address = address ?: "",
        city = city ?: "",
        zipCode = zipCode ?: "",
        state = StateData(abbreviation = state),
        phone = unformatPhoneNumber(phone ?: ""),
        cell = unformatPhoneNumber(cell ?: "")
    )
}