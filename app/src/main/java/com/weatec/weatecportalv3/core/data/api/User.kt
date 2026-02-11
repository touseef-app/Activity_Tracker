package com.weatec.weatecportalv3.core.data.api

import com.weatec.weatecportalv3.features.roles.data.Role
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 07/05/2025
 */
@Serializable
data class User(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("username_tx")
    val userName: String? = null,
    @SerializedName("company_tx")
    val companyName: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("address_tx")
    val address: String? = null,
    @SerializedName("cell_tx")
    val cell: String? = null,
    @SerializedName("phone_tx")
    val phone: String? = null,
    @SerializedName("role")
    val role: Role = Role(),
    @SerializedName("pivot")
    val pivot: Pivot = Pivot(),

    @SerializedName("contact_link_id")
    val contactLinkId: Int? = null,

    @SerializedName("external_user_id")
    val externalUserId: String? = null,
    @SerializedName("city_tx")
    val city: String? = null,
    @SerializedName("state_tx")
    val state: String? = null,
    @SerializedName("zip_tx")
    val zipCode: String? = null,
    @SerializedName("primarycontact_name_tx")
    val primaryContactName: String? = null,
    @SerializedName("primarycontact_email_tx")
    val primaryContactEmail: String? = null,
    @SerializedName("primarycontact_phone_tx")
    val primaryContactPhone: String? = null,
    @SerializedName("primarycontact_cell_tx")
    val primaryContactCell: String? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
    @SerializedName("mod_dt")
    val modAt: String? = null,
    @SerializedName("activ_yn")
    val activeYn: String? = null,
    @SerializedName("ref_user_cd")
    val refUserCd: String? = null,
    @SerializedName("note_tx")
    val note: String? = null,
    @SerializedName("last_login_at")
    val lastLoginAt: String? = null,
    @SerializedName("force_change_pass")
    val forceChangePass: String? = null,
    @SerializedName("inv_plan_tx")
    val invPlan: String? = null,
    @SerializedName("billable_yn")
    val billableYn: String? = null,
    @SerializedName("lastbill_dt")
    val lastBillDate: String? = null,
    @SerializedName("deacon_approval_dt")
    val deaconApprovalDate: String? = null,
    @SerializedName("device_bill_type_tx")
    val deviceBillType: String? = null,
    @SerializedName("role_id")
    val roleId: Int? = null,
    @SerializedName("manual_device_count")
    val manualDeviceCount: Int? = null,
    @SerializedName("user_congregation")
    val userCongregation: String? = null,
    @SerializedName("device_count")
    val deviceCount: Int? = null,

    )

@Serializable
data class Pivot(
    @SerializedName("ref_contact_type_cd")
    val refContactTypeCd: String? = null,
    @SerializedName("users_id")
    val usersId: Int? = null,
)