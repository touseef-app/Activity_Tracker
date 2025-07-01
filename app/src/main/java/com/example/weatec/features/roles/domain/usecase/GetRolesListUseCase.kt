package com.example.weatec.features.roles.domain.usecase

import com.example.weatec.features.roles.data.Role
import com.example.weatec.features.roles.domain.repository.RolesRepository

class GetRolesListUseCase(private val repository: RolesRepository) {
    suspend operator fun invoke(): Result<List<Role>> {
        return repository.getRolesList()
    }
}