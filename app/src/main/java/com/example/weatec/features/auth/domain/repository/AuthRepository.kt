package com.example.weatec.features.auth.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse

interface AuthRepository {
    suspend fun signIn(signInInfo: SignInInfo): Result<SignInResponse>

    suspend fun forgotPassword(username: String, phone: String, email: String?, resendToken: Boolean?): Result<NoData>
}