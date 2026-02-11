package com.weatec.weatecportalv3.features.users.data.api

import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 28/05/2025
 */
@Serializable
data class AddUserRequest(
    @SerializedName("activ_yn")
    val activeYN: String = "Y",
    @SerializedName("address_tx")
    val address: String,
    @SerializedName("billable_yn")
    val billable: String?,
    @SerializedName("cell_tx")
    val cell: String,
    @SerializedName("city_tx")
    val city: String,
    @SerializedName("company_tx")
    val company: String? = null,
    @SerializedName("congregation")
    val congregation: Int,
    @SerializedName("contacts")
    val contacts: List<Contact>,
    @SerializedName("division_access")
    val divisionAccess: List<String>,
    @SerializedName("email_tx")
    val email: String,
    @SerializedName("hash_tx")
    val password: String,
    @SerializedName("retypePassword")
    val confirmPassword: String,
    @SerializedName("manual_device_count")
    @Contextual
    val manualDeviceCount: Any? = null,
    @SerializedName("name_tx")
    val name: String,
    @SerializedName("note_tx")
    val note: String?,
    @SerializedName("phone_tx")
    val phone: String,
    @SerializedName("role_id")
    val roleId: Int,
    @SerializedName("role")
    val role: Role? = null,
    @SerializedName("state_tx")
    val state: String,
    @SerializedName("type")
    val wmrcGroupType: String,
    @SerializedName("username_tx")
    val userName: String,
    @SerializedName("zip_tx")
    val zip: String,
)