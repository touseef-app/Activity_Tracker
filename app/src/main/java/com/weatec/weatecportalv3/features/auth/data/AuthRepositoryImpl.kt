package com.weatec.weatecportalv3.features.auth.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.domain.PreferencesRepository
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.auth.data.api.AuthService
import com.weatec.weatecportalv3.features.auth.data.api.ForgotPasswordRequest
import com.weatec.weatecportalv3.features.auth.data.api.PhoneDetail
import com.weatec.weatecportalv3.features.auth.data.api.ResetPasswordRequest
import com.weatec.weatecportalv3.features.auth.data.api.SignInInfo
import com.weatec.weatecportalv3.features.auth.data.api.SignInResponse
import com.weatec.weatecportalv3.features.auth.data.api.Username
import com.weatec.weatecportalv3.features.auth.data.api.VerifyOtpRequest
import com.weatec.weatecportalv3.features.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val authService: AuthService
) : AuthRepository, BaseRepository(context = context) {

    override suspend fun getCurrentUser(): Result<SignInResponse> {
        val result = getResult(
            apiCall = { authService.getCurrentUser() },
            mapper = { it.data }
        )

//        result.getOrNull()?.currentUser?.let { currentUser ->
//            preferencesRepository.saveUser(currentUser)
//        }

        return result
    }

    override suspend fun signIn(signInInfo: SignInInfo): Result<SignInResponse> {
        val result = getResult(
            apiCall = { authService.signInWithEmail(signInInfo) },
            mapper = { it.data }
        )

        result.getOrNull()?.accessToken?.let { token ->
            preferencesRepository.saveUserToken(token)
        }
//        result.getOrNull()?.currentUser?.let { currentUser ->
//            preferencesRepository.saveUser(currentUser)
//        }

        return result
    }

    override suspend fun forgotPassword(username: String, phone: String, email: String?, resendToken: Boolean?): Result<String> {
        return getResult(
            apiCall = { authService.forgotPassword(
                ForgotPasswordRequest(
                    email = email,
                    phone = phone,
                    resendToken = resendToken,
                    userName = username
                )
            ) },
            mapper = { it.message }
        )
    }

    override suspend fun getUsernames(email: String): Result<List<Username>> {
        return getResult(
            apiCall = { authService.getUserNames(email) },
            mapper = { it.data}
        )
    }

    override suspend fun getPhonesList(username: String): Result<List<PhoneDetail>> {
        return getResult(
            apiCall = { authService.getPhonesList(username) },
            mapper = { it.data }
        )
    }

    override suspend fun verifyOtp(username: String, otp: String): Result<String> {
        return  getResult(
            apiCall = { authService.verifyOtp(VerifyOtpRequest(username, otp))},
            mapper = { it.message }
        )
    }

    override suspend fun resetPassword(token: String, password: String): Result<NoData> {
        return  getResult(
            apiCall = { authService.resetPassword(ResetPasswordRequest(token, password))},
            mapper = { it.data }
        )
    }

}