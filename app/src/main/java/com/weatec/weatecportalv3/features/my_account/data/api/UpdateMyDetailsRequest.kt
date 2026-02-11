package com.weatec.weatecportalv3.features.my_account.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateMyDetailsRequest(
    @SerializedName("user_id") val userId: Int?,
    @SerializedName("name_tx") val name: String? = null,
    @SerializedName("username_tx") val userName: String? = null,
    @SerializedName("company_tx") val companyName: String? = null,
    @SerializedName("email_tx") val email: String? = null,
    @SerializedName("address_tx") val address: String? = null,
    @SerializedName("cell_tx") val cell: String? = null,
    @SerializedName("phone_tx") val phone: String? = null,
    @SerializedName("city_tx") val city: String? = null,
    @SerializedName("state_tx") val state: String? = null,
    @SerializedName("zip_tx") val zipCode: String? = null,
    @SerializedName("activ_yn") val activeYn: String? = null,
    @SerializedName("device_bill_type_tx") val deviceBillType: String? = null,
    @SerializedName("manual_device_count") val manualDeviceCount: String? = null,
    @SerializedName("password") val password: String? = null,
    @SerializedName("pwdverify") val verifyPassword: String? = null,
    @SerializedName("role_id") val roleId: Int?,
    @SerializedName("_method") val method: String? = "PUT",
)