package com.example.weatec.features.users.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import com.example.weatec.features.users.data.api.GetUsersRequest

interface UsersRepository {

    suspend fun getUsersList(params: GetUsersRequest): Result<PaginationResponse<List<User>>>

    suspend fun getRoles(pagination: Boolean): Result<List<Role>>

}
