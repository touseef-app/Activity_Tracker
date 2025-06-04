package com.example.weatec.features.incidents.data

import com.google.gson.annotations.SerializedName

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
)