package com.example.weatec.features.users.domain

import android.content.Context
import android.util.Log
import com.example.weatec.R
import com.example.weatec.features.roles.data.Role
import com.example.weatec.core.utils.ConfirmPasswordValidator
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.PhoneValidator
import com.example.weatec.core.utils.ZipCodeValidator

data class UserLoginInfo(
    val userName: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val userType: Role? = null,
    val lastMonthLoginHistory: String = "",
){
    /*fun validateMe(): UserLoginInfo?{
        if (userName.isEmpty()
            || password.isEmpty()
            || (!ConfirmPasswordValidator(false, password).validate(confirmPassword).isValid)
            || userType == null
        ) {
            return null
        }
        return  this
    }
    fun validateMeWithoutPassword(): UserLoginInfo?{
        if ( userName.isEmpty() || userType == null || password != confirmPassword) {
            return null
        }
        return  this
    }*/

    fun validateMe(context: Context): ValidationResult<UserLoginInfo>{

        return when {
            userName.isEmpty() -> ValidationResult(null,context.getString(R.string.user_name))
            password.isEmpty() -> ValidationResult(null,context.getString(R.string.password))
            !ConfirmPasswordValidator(false, password).validate(confirmPassword).isValid -> ValidationResult(null,context.getString(R.string.confirm_password))
            userType == null -> ValidationResult(null, context.getString(R.string.user_type))
            else -> ValidationResult(this, null)
        }
    }

    fun validateMeWithoutPassword(context: Context): ValidationResult<UserLoginInfo>{

        return when {
            userName.isEmpty() -> ValidationResult(null,context.getString(R.string.user_name))
            userType == null -> ValidationResult(null, context.getString(R.string.user_type))
            password != confirmPassword -> ValidationResult(null,context.getString(R.string.confirm_password))
            else -> ValidationResult(this, null)
        }
    }
}