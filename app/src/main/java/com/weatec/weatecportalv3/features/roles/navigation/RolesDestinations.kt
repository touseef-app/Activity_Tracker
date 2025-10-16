package com.weatec.weatecportalv3.features.roles.navigation

import kotlinx.serialization.Serializable


@Serializable object RolesGraph

@Serializable object RolesList

@Serializable data class AssignPermissions(val roleId: Int, val roleName: String)