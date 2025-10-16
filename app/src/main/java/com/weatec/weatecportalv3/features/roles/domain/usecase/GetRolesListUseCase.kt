package com.weatec.weatecportalv3.features.roles.domain.usecase

import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.features.roles.domain.repository.RolesRepository

class GetRolesListUseCase(private val repository: RolesRepository) {
    suspend operator fun invoke(): Result<List<Role>> {
        return repository.getRolesList()
    }
}