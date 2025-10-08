package com.example.weatec.features.users.domain

import android.content.Context
import com.example.weatec.R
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

    fun validateAndFindInvalidField(context: Context): ValidationResult<UserPersonalInfo> {
        return when {
            fullName.isEmpty() -> ValidationResult(null, context.getString(R.string.full_name))
            !EmailValidator().validate(email).isValid -> ValidationResult(null, context.getString(R.string.email))
            address.isEmpty() -> ValidationResult(null, context.getString(R.string.address))
            state == null -> ValidationResult(null, context.getString(R.string.state))
            city.isEmpty() -> ValidationResult(null, context.getString(R.string.city))
            !ZipCodeValidator(false).validate(zipCode).isValid -> ValidationResult(null, context.getString(R.string.zip_code))
            !PhoneValidator(false).validate(primaryPhone).isValid -> ValidationResult(null, context.getString(R.string.primary))
            !PhoneValidator(true).validate(secondaryPhone).isValid -> ValidationResult(null, context.getString(R.string.secondary))
            else -> ValidationResult(this, null)
        }
    }
}

data class ValidationResult<T>(
    val user: T?,
    val focusFieldKey: String?
)