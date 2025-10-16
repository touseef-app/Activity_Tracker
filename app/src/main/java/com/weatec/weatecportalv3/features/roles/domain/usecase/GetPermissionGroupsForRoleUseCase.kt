package com.weatec.weatecportalv3.features.roles.domain.usecase

import com.weatec.weatecportalv3.features.roles.data.PermissionGroup
import com.weatec.weatecportalv3.features.roles.domain.repository.RolesRepository

class GetPermissionGroupsForRoleUseCase(private val repository: RolesRepository) {
    suspend operator fun invoke(roleId: Int): Result<List<PermissionGroup>> {
        return repository.getPermissionGroups(roleId)
    }
}