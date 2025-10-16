package com.weatec.weatecportalv3.features.roles.domain.usecase

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.roles.data.api.UpdatePermissionRequest
import com.weatec.weatecportalv3.features.roles.domain.repository.RolesRepository

class UpdatePermissionsUseCase(private val repository: RolesRepository) {
    suspend operator fun invoke(params: UpdatePermissionRequest): Result<NoData> {
        return repository.updatePermissions(params)
    }
}