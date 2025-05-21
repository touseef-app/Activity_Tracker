package com.example.weatec.features.users.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface UsersService {

    @POST(EndPoint.USERS_FILTER)
    suspend fun getUsers(
        @Body body: GetUsersRequest
    ): Response<ApiResponse<PaginationResponse<List<User>>>>

    @GET(EndPoint.ROLES)
    suspend fun getRoles(
        @Query("pagination") pagination : Boolean = false
    ): Response<ApiResponse<List<Role>>>

    private object EndPoint {
        const val USERS_FILTER = "users/filter"
        const val ROLES = "roles"
    }
}