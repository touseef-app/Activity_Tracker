package com.weatec.weatecportalv3.features.roles.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.roles.data.PermissionGroup
import com.weatec.weatecportalv3.features.roles.data.Role
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface RolesService {

    @POST(EndPoint.UPDATE_PERMISSIONS)
    suspend fun updatePermissions(@Body body: UpdatePermissionRequest): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_ROLES_LIST)
    suspend fun getRolesList(): Response<ApiResponse<List<Role>>>

    @GET(EndPoint.GET_PERMISSIONS)
    suspend fun getPermissionGroups(): Response<ApiResponse<List<PermissionGroup>>>

    @GET(EndPoint.GET_PERMISSIONS_ROLE)
    suspend fun getPermissionGroups(@Path("role_id") roleId: Int): Response<ApiResponse<List<PermissionGroup>>>

    private object EndPoint {
        const val GET_ROLES_LIST = "roles/get_roles_wp"
        const val GET_PERMISSIONS = "permissions"
        const val GET_PERMISSIONS_ROLE = "permissions/role/{role_id}"
        const val UPDATE_PERMISSIONS = "permissions/store"
    }
}