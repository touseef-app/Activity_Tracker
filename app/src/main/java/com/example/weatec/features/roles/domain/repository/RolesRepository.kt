package com.example.weatec.features.roles.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.roles.data.PermissionGroup
import com.example.weatec.features.roles.data.Role
import com.example.weatec.features.roles.data.api.UpdatePermissionRequest

interface RolesRepository {

    suspend fun updatePermissions(params: UpdatePermissionRequest): Result<NoData>

    suspend fun getRolesList(): Result<List<Role>>

    suspend fun getPermissionGroups(): Result<List<PermissionGroup>>

    suspend fun getPermissionGroups(roleId: Int): Result<List<PermissionGroup>>

}