package com.example.weatec.features.auth.data.api
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {

    @POST(EndPoint.SIGN_IN)
    suspend fun signInWithEmail(
        @Body body: SignInInfo
    ): Response<ApiResponse<SignInResponse>>

    @POST(EndPoint.FORGOT_PASSWORD)
    suspend fun forgotPassword(
        @Body body: ForgotPasswordRequest
    ): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val SIGN_IN = "login"
        const val FORGOT_PASSWORD = "forgot_password"
    }
}