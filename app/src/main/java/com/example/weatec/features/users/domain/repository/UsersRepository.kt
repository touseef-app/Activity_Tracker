package com.example.weatec.features.users.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import com.example.weatec.features.users.data.api.AddUserRequest
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.users.data.api.GroupFilterData
import com.example.weatec.features.users.data.api.GroupFilterRequest
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.data.api.WmrcGroupData

interface UsersRepository {

    suspend fun getUsersList(params: GetUsersRequest): Result<PaginationResponse<List<User>>>

    suspend fun getRoles(pagination: Boolean): Result<List<Role>>

    suspend fun getAllStates(): Result<List<StateData>>

    suspend fun getGroupsFilter(body: GroupFilterRequest): Result<List<GroupFilterData>>

    suspend fun getWmrcGroup(id: Int): Result<List<WmrcGroupData>>

    suspend fun addUser(request: AddUserRequest): Result<NoData>

}
