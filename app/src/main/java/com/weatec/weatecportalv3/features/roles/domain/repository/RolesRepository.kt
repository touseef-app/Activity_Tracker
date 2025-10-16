package com.weatec.weatecportalv3.features.roles.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.roles.data.PermissionGroup
import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.features.roles.data.api.UpdatePermissionRequest

interface RolesRepository {

    suspend fun updatePermissions(params: UpdatePermissionRequest): Result<NoData>

    suspend fun getRolesList(): Result<List<Role>>

    suspend fun getPermissionGroups(): Result<List<PermissionGroup>>

    suspend fun getPermissionGroups(roleId: Int): Result<List<PermissionGroup>>

}