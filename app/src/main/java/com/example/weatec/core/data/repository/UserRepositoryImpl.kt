package com.example.weatec.core.data.repository

import android.content.Context
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.UserService
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.core.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow


class UserRepositoryImpl(
    private val context: Context,
    private val userService: UserService
) : UserRepository, BaseRepository(context = context) {

    override suspend fun logout(): Flow<ApiResource<ApiResponse<NoData>>> {
        return getResult { userService.logout() }

    }

}