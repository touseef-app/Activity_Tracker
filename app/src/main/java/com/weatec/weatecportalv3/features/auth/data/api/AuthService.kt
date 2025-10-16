package com.weatec.weatecportalv3.features.auth.data.api
import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthService {

    @POST(EndPoint.SIGN_IN)
    suspend fun signInWithEmail(
        @Body body: SignInInfo
    ): Response<ApiResponse<SignInResponse>>

    @POST(EndPoint.FORGOT_PASSWORD)
    suspend fun forgotPassword(
        @Body body: ForgotPasswordRequest
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_USER_INFO)
    suspend fun getUserNames(
        @Query("email_tx") email: String?,
    ): Response<ApiResponse<List<Username>>>

    @GET(EndPoint.GET_USER_INFO)
    suspend fun getPhonesList(
        @Query("username_tx") userName: String?,
    ): Response<ApiResponse<List<PhoneDetail>>>

    @POST(EndPoint.VERIFY_OTP)
    suspend fun verifyOtp(
        @Body body: VerifyOtpRequest
    ): Response<ApiResponse<NoData>>

    @POST(EndPoint.RESET_PASSWORD)
    suspend fun resetPassword(
        @Body body: ResetPasswordRequest
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.CURRENT_USER)
    suspend fun getCurrentUser(): Response<ApiResponse<SignInResponse>>

    private object EndPoint {
        const val SIGN_IN = "login"
        const val FORGOT_PASSWORD = "forgot_password"
        const val GET_USER_INFO = "get_user_info_by_username_or_email"
        const val VERIFY_OTP = "verify_otp"
        const val RESET_PASSWORD = "reset_password"
        const val CURRENT_USER = "users/current_user"
    }
}