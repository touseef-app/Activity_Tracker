package com.example.weatec.features.auth.data.api
import com.example.weatec.core.data.api.ApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {

    @POST(Path.SIGN_IN)
    suspend fun signInWithEmail(
        @Body body: SignInInfo
    ): Response<ApiResponse<SignInResponse>>

    private object Path {
        const val SIGN_IN = "login"
    }
}