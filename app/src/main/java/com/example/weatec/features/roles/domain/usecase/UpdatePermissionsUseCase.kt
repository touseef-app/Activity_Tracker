package com.example.weatec.features.roles.domain.usecase

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.roles.data.PermissionGroup
import com.example.weatec.features.roles.data.api.UpdatePermissionRequest
import com.example.weatec.features.roles.domain.repository.RolesRepository

class UpdatePermissionsUseCase(private val repository: RolesRepository) {
    suspend operator fun invoke(params: UpdatePermissionRequest): Result<NoData> {
        return repository.updatePermissions(params)
    }
}