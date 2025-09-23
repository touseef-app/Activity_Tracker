package com.example.weatec.features.auth.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.auth.data.api.AuthService
import com.example.weatec.features.auth.data.api.ForgotPasswordRequest
import com.example.weatec.features.auth.data.api.ResetPasswordRequest
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.data.api.Username
import com.example.weatec.features.auth.data.api.VerifyOtpRequest
import com.example.weatec.features.auth.domain.repository.AuthRepository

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
            apiCall = { authService.forgotPassword(ForgotPasswordRequest(email = email, phone = phone, resendToken = resendToken,userName = username)) },
            mapper = { it.message }
        )
    }

    override suspend fun getUsernames(email: String): Result<List<Username>> {
        return getResult(
            apiCall = { authService.getUserNames(email) },
            mapper = { it.data}
        )
    }

    override suspend fun getPhonesList(username: String): Result<List<String>> {
        return getResult(
            apiCall = { authService.getPhonesList(username) },
            mapper = {
                val phones = mutableListOf<String>()
                it.data.phone?.let { phone ->
                    phones.add(phone)
                }
                it.data.cell?.let { cell ->
                    phones.add(cell)
                }
                phones
            }
        )
    }

    override suspend fun verifyOtp(username: String, otp: String): Result<String> {
        return  getResult(
            apiCall = { authService.verifyOtp(VerifyOtpRequest(username,otp))},
            mapper = { it.message }
        )
    }

    override suspend fun resetPassword(token: String, password: String): Result<NoData> {
        return  getResult(
            apiCall = { authService.resetPassword(ResetPasswordRequest(token,password))},
            mapper = { it.data }
        )
    }

}