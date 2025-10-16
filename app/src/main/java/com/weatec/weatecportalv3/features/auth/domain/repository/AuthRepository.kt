package com.weatec.weatecportalv3.features.auth.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.auth.data.api.PhoneDetail
import com.weatec.weatecportalv3.features.auth.data.api.SignInInfo
import com.weatec.weatecportalv3.features.auth.data.api.SignInResponse
import com.weatec.weatecportalv3.features.auth.data.api.Username

interface AuthRepository {
    suspend fun signIn(signInInfo: SignInInfo): Result<SignInResponse>

    suspend fun forgotPassword(username: String, phone: String, email: String?, resendToken: Boolean?): Result<String>

    suspend fun getUsernames(email: String): Result<List<Username>>

    suspend fun getPhonesList(username: String): Result<List<PhoneDetail>>

    suspend fun verifyOtp(username: String, otp: String): Result<String>

    suspend fun resetPassword(token: String, password: String): Result<NoData>

    suspend fun getCurrentUser(): Result<SignInResponse>
}