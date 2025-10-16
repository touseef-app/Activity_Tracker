package com.weatec.weatecportalv3.features.roles.domain.usecase

import com.weatec.weatecportalv3.features.roles.data.PermissionGroup
import com.weatec.weatecportalv3.features.roles.domain.repository.RolesRepository

class GetPermissionGroupsUseCase(private val repository: RolesRepository) {
    suspend operator fun invoke(): Result<List<PermissionGroup>> {
        return repository.getPermissionGroups()
    }
}