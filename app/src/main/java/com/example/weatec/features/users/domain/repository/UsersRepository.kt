package com.example.weatec.features.users.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import com.example.weatec.features.users.data.api.Contact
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

    suspend fun getContacts(page: Int, perPage: Int, order : String, select : String): Result<PaginationResponse<List<Contact>>>

    suspend fun addNewContact(contact : Contact): Result<Contact>

}
