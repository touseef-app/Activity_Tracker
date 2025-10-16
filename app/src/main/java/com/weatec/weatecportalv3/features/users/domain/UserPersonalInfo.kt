package com.weatec.weatecportalv3.features.users.domain

import android.content.Context
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.core.utils.PhoneValidator
import com.weatec.weatecportalv3.core.utils.ZipCodeValidator
import com.weatec.weatecportalv3.core.data.StateData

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
    val data: T?,
    val focusFieldKey: String?
)