package com.example.weatec.features.auth.domain.repository

import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signIn(signInInfo: SignInInfo): Flow<ApiResource<ApiResponse<SignInResponse>>>

}