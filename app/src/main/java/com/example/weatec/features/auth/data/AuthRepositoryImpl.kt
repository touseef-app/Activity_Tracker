package com.example.weatec.features.auth.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.auth.data.api.AuthService
import com.example.weatec.features.auth.data.api.ForgotPasswordRequest
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val authService: AuthService
) : AuthRepository, BaseRepository(context = context) {


    override suspend fun signIn(signInInfo: SignInInfo): Result<SignInResponse> {
        val result = getResult(
            apiCall = { authService.signInWithEmail(signInInfo) },
            mapper = { it.data }
        )

        result.getOrNull()?.accessToken?.let { token ->
            preferencesRepository.saveUserToken(token)
        }
        result.getOrNull()?.currentUser?.let { currentUser ->
            preferencesRepository.saveUser(currentUser)
        }

        return result
    }

    override suspend fun forgotPassword(username: String, phone: String, email: String?, resendToken: Boolean?): Result<NoData> {
        return getResult(
            apiCall = { authService.forgotPassword(ForgotPasswordRequest(email = email, phone = phone, resendToken = resendToken,userName = username)) },
            mapper = { it.data }
        )
    }
}