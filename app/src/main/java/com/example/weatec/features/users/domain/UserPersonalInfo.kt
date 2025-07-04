package com.example.weatec.features.users.domain

import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.PhoneValidator
import com.example.weatec.core.utils.ZipCodeValidator
import com.example.weatec.core.data.StateData

data class UserPersonalInfo(
    val fullName: String = "",
    val companyName: String = "",
    val email: String = "",
    val address: String = "",
    val city: String = "",
    val zipCode: String = "",
    val primaryPhone: String = "",
    val secondaryPhone: String = "",
    val state: StateData? = null,
    val userId: Int? = null,
    val createdDate: String? = null
){

    fun validateMe() : UserPersonalInfo?{
        if (fullName.isEmpty()
            || (!EmailValidator().validate(email).isValid)
            || (address.isEmpty())
            || (state == null)
            || (city.isEmpty())
            || (!ZipCodeValidator(false).validate(zipCode).isValid)
            || (!PhoneValidator(false).validate(primaryPhone).isValid)
            || (!PhoneValidator(true).validate(secondaryPhone).isValid)
        ) {
            return null
        }
        return this
    }
}