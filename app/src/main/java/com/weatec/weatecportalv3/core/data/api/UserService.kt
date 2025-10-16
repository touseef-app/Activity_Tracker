package com.weatec.weatecportalv3.core.data.api

import retrofit2.Response
import retrofit2.http.POST

interface UserService {

    @POST(EndPoint.LOGOUT)
    suspend fun logout(): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val LOGOUT = "logout"
    }
}