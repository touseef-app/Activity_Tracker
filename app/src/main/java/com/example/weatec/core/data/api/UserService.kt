package com.example.weatec.core.data.api

import retrofit2.Response
import retrofit2.http.GET

interface UserService {

    @GET(Path.LOGOUT)
    suspend fun logout(): Response<ApiResponse<NoData>>

    private object Path {
        const val LOGOUT = "logout"
    }
}