package com.example.weatec.features.incidents.data

import com.example.weatec.core.presentation.ColorType


enum class UserType(val id: Int, val label: String, val colors: ColorType) {
//    ADMIN, USER, WMRC, APP_REVIEW, INITIAL_REVIEW;

    /*fun color(): ColorType {
            return when (this) {
                UserType.ADMIN -> ColorType.Green
                UserType.USER -> ColorType.Blue
                UserType.WMRC -> ColorType.Orange
                UserType.APP_REVIEW -> ColorType.Purple
                UserType.INITIAL_REVIEW -> ColorType.Gray
            }
        }*/
    ADMIN(1, "ADMIN", colors = ColorType.Green),
    APP_REVIEWER(2, "APP_REVIEWER", colors = ColorType.Purple),
    DEACON(3, "DEACON", colors = ColorType.Gray),
    INITIAL_REVIEW(4, "INITIAL_REVIEW", colors = ColorType.Gray),
    USER(5, "USER", colors = ColorType.Aqua),
    USER_NOT_BILLABLE(6, "USER_NOT_BILLABLE", colors = ColorType.Gray),
    WMRC(7, "WMRC", colors = ColorType.Orange),
    WMRC_W_APP_REVIEW(8, "WMRC", colors = ColorType.Orange),
    UNKNOWN(-1, "UNKNOWN", colors = ColorType.UnknownColor);
    companion object {
        operator fun invoke(id: Int) = UserType.entries.find { it.id == id } ?: UNKNOWN
    }
}

//data class User(
//    val name: String,
//    val type: UserType,
//    val email: String = "jonathan@techsupportonellc.com",
//    val alternateEmail: String = "jonathan@techsupportonellc.com",
//    val companyName: String = "Tech Support One LLC",
//    val primaryPhone: String = "(717)723-8903",
//    val secondaryPhone: String = "(717)940-9128",
//    val location: String = "40 Sportsman Lane\nVelit qui velit sun\nAL, 54535"
//) {
//
//}