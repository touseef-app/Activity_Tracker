package com.example.weatec.features.incidents.data

import com.example.weatec.core.presentation.ColorType


enum class UserType {
    ADMIN, USER, WMRC, APP_REVIEW, INITIAL_REVIEW;

    fun color(): ColorType {
        return when (this) {
            UserType.ADMIN -> ColorType.Green
            UserType.USER -> ColorType.Blue
            UserType.WMRC -> ColorType.Orange
            UserType.APP_REVIEW -> ColorType.Purple
            UserType.INITIAL_REVIEW -> ColorType.Gray
        }
    }
}

data class User(
    val name: String,
    val type: UserType,
    val email: String = "jonathan@techsupportonellc.com",
    val alternateEmail: String = "jonathan@techsupportonellc.com",
    val companyName: String = "Tech Support One LLC",
    val primaryPhone: String = "(717)723-8903",
    val secondaryPhone: String = "(717)940-9128",
    val location: String = "40 Sportsman Lane\nVelit qui velit sun\nAL, 54535"
) {

}

