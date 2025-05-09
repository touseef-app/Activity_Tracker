package com.example.weatec.features.auth.data

import android.content.Context
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.auth.data.api.AuthService
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val context: Context,
    private val authService: AuthService
) : AuthRepository, BaseRepository(context = context) {


    override suspend fun signIn(signInInfo: SignInInfo): Flow<ApiResource<ApiResponse<SignInResponse>>> {
        return getResult { authService.signInWithEmail(signInInfo) }
    }
}