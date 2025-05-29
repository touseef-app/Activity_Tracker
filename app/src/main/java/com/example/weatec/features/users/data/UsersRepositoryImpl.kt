package com.example.weatec.features.users.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.users.data.api.AddUserRequest
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.users.data.api.GroupFilterData
import com.example.weatec.features.users.data.api.GroupFilterRequest
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.data.api.UsersService
import com.example.weatec.features.users.data.api.WmrcGroupData
import com.example.weatec.features.users.domain.repository.UsersRepository

class UsersRepositoryImpl(
    private val context: Context,
    private val usersService: UsersService
) : UsersRepository, BaseRepository(context = context) {

    override suspend fun getUsersList(params: GetUsersRequest): Result<PaginationResponse<List<User>>> {
        return getResult(
            apiCall =  { usersService.getUsers(params) },
            mapper = {
                it.data
            })
    }

    override suspend fun getRoles(pagination: Boolean): Result<List<Role>> {
        return getResult(
            apiCall =  { usersService.getRoles(pagination) },
            mapper = {
                it.data
            })
    }

    override suspend fun getAllStates(): Result<List<StateData>> {
        return getResult(
            apiCall = { usersService.getAllStates() },
            mapper = { it.data }
        )
    }

    override suspend fun getGroupsFilter(body: GroupFilterRequest): Result<List<GroupFilterData>> {
        return getResult(
            apiCall = {usersService.getGroupsFilter(body)},
            mapper = {it.data}
        )
    }

    override suspend fun getWmrcGroup(id: Int): Result<List<WmrcGroupData>> {
        return getResult(
            apiCall = {usersService.getWmrcGroup(id)},
            mapper = {it.data}
        )
    }

    override suspend fun addUser(request: AddUserRequest): Result<NoData> {
        return getResult(
            apiCall = { usersService.addUser(request) },
            mapper = { it.data }
        )
    }

}