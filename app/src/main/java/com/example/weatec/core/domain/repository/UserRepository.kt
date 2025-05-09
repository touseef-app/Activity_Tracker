package com.example.weatec.core.domain.repository

import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    suspend fun logout(): Flow<ApiResource<ApiResponse<NoData>>>
}