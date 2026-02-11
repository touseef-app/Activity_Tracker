package com.weatec.weatecportalv3.features.users.data.api

import com.weatec.weatecportalv3.features.roles.data.Role
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 13/06/2025
 */
@Serializable
data class UpdateUserRequest(
    @SerializedName("activ_yn")
    val activeYn: String?,
    @SerializedName("address_tx")
    val address: String?,
    @SerializedName("backupType")
    val wmrcGroup: String?,
    @SerializedName("billable_yn")
    val billableYn: String?,
    @SerializedName("cell_tx")
    val cell: String?,
    @SerializedName("city_tx")
    val city: String?,
    @SerializedName("company_tx")
    val company: String?,
    @SerializedName("congregation")
    val congregation: Int,
    @SerializedName("device_bill_type_tx")
    val deviceBillType: String?,
    @SerializedName("division_access")
    val divisionAccess: List<String> = emptyList(),
    @SerializedName("backupDivisionAccess")
    val backupDivisionAccess: List<String> = emptyList(),
    @SerializedName("update_congregation_users_contacts")
    val updateCongregationUsersContacts: Boolean? = null,
    @SerializedName("update_user_contact")
    val updateUserContact: Boolean? = null,
    @SerializedName("email_tx")
    val email: String,
    @SerializedName("name_tx")
    val name: String,
    @SerializedName("note_tx")
    val note: String?,
    @SerializedName("phone_tx")
    val phone: String?,
    @SerializedName("ref_user_cd")
    val roleName: String?,
    @SerializedName("role")
    val role: Role?,
    @SerializedName("role_id")
    val roleId: Int?,
    @SerializedName("state_tx")
    val state: String?,
    @SerializedName("type")
    val wmrcType: String?,
    @SerializedName("user_id")
    val userId: Int?,
    @SerializedName("username_tx")
    val username: String?,
    @SerializedName("zip_tx")
    val zip: String?,
    @SerializedName("hash_tx")
    val password: String? = null,
    @SerializedName("retypePassword")
    val confirmPassword: String? = null,
    @SerializedName("_method")
    val method: String? = "PUT",

    )