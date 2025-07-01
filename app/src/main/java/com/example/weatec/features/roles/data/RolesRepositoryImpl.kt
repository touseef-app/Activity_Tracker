package com.example.weatec.features.roles.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.roles.data.Role
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.roles.data.api.RolesService
import com.example.weatec.features.roles.data.api.UpdatePermissionRequest
import com.example.weatec.features.roles.domain.repository.RolesRepository


class RolesRepositoryImpl(
    private val context: Context,
    private val service: RolesService
) : RolesRepository, BaseRepository(context = context) {

    override suspend fun getRolesList(): Result<List<Role>> {
        return getResult(
            apiCall = { service.getRolesList() },
            mapper = {
                it.data
            })
    }

    override suspend fun getPermissionGroups(): Result<List<PermissionGroup>> {
        return getResult(
            apiCall = { service.getPermissionGroups() },
            mapper = {
                it.data
            })
    }

    override suspend fun getPermissionGroups(roleId: Int): Result<List<PermissionGroup>> {
        return getResult(
            apiCall = { service.getPermissionGroups(roleId) },
            mapper = {
                it.data
            })
    }

    override suspend fun updatePermissions(params: UpdatePermissionRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updatePermissions(params) },
            mapper = {
                it.data
            })
    }

}