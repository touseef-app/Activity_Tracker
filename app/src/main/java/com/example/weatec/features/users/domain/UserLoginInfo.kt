package com.example.weatec.features.users.domain

import com.example.weatec.features.roles.data.Role
import com.example.weatec.core.utils.ConfirmPasswordValidator

data class UserLoginInfo(
    val userName: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val userType: Role? = null,
    val lastMonthLoginHistory: String = "",
){
    fun validateMe(): UserLoginInfo?{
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
    }
}