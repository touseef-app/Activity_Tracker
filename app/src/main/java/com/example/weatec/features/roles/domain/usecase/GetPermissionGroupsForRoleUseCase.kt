package com.example.weatec.features.roles.domain.usecase

import com.example.weatec.features.roles.data.PermissionGroup
import com.example.weatec.features.roles.domain.repository.RolesRepository

class GetPermissionGroupsForRoleUseCase(private val repository: RolesRepository) {
    suspend operator fun invoke(roleId: Int): Result<List<PermissionGroup>> {
        return repository.getPermissionGroups(roleId)
    }
}