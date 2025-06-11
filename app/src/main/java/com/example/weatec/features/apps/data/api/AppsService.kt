package com.example.weatec.features.apps.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppInfo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST


interface AppsService {

    @POST(EndPoint.GET_APPS)
    suspend fun getApps(
        @Body body: GetAppsRequest
    ): Response<ApiResponse<PaginationResponse<List<AppInfo>>>>

    @POST(EndPoint.GET_APP_GROUPS)
    suspend fun getAppGroups(
        @Body body: GetAppGroupsRequest
    ): Response<ApiResponse<PaginationResponse<List<AppGroup>>>>

    private object EndPoint {
        const val GET_APPS = "app_list/filter"
        const val GET_APP_GROUPS = "app_groups/filter"
    }
}