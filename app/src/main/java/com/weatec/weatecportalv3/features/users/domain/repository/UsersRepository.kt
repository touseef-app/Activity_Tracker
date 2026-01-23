package com.weatec.weatecportalv3.features.users.domain.repository

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.users.data.ChurchDirectoryLogin
import com.weatec.weatecportalv3.features.users.data.RuleData
import com.weatec.weatecportalv3.features.users.data.api.AddUserRequest
import com.weatec.weatecportalv3.features.users.data.api.GetUsersRequest
import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.features.users.data.api.EmailNewPasswordRequest
import com.weatec.weatecportalv3.features.users.data.api.LoginHistoryResponse
import com.weatec.weatecportalv3.features.users.data.api.TempDivisionAccessResponse
import com.weatec.weatecportalv3.features.users.data.api.UpdateUserRequest
import com.weatec.weatecportalv3.features.users.data.api.UserDetails

interface UsersRepository {

    suspend fun getUsers(params: GetUsersRequest): Result<PaginationResponse<List<User>>>

    suspend fun getRoles(pagination: Boolean): Result<List<Role>>

    suspend fun getAllStates(): Result<List<StateData>>

    suspend fun addUser(request: AddUserRequest): Result<NoData>

    suspend fun getUserRules(userId: Int,page: Int,perPage: Int): Result<PaginationResponse<List<RuleData>>>

    suspend fun getChurchDirectoryLogins(userId: Int, order: String, pagination: String): Result<List<ChurchDirectoryLogin>>

    suspend fun deleteChurchDirectoryLogin(userId: Int): Result<String>

    suspend fun getUserContacts(userId: Int, activeYN: String): Result<PaginationResponse<Map<ContactCategory, Contact>>>

    suspend fun updateUserContact(activeYN: String, contactId: Int, refContactTypeCd: String, userId: String ): Result<String>

    suspend fun removeUserContact(contactId: Int, refContactTypeCd: String, userId: String ): Result<String>

    suspend fun getLoginHistory(pagination: String, userId: String ): Result<List<LoginHistoryResponse>>

    suspend fun getTempDivision(userId: Int): Result<List<TempDivisionAccessResponse>>

    suspend fun getUserDetail(userId: Int, primaryCongregation: String ): Result<List<UserDetails>>

    suspend fun getCongregationType(groupId: Int, userId: Int): Result<List<WmrcGroupData>>

    suspend fun updateUser(userId: Int, body: UpdateUserRequest): Result<String>

    suspend fun deleteUser(userId: Int): Result<String>

    suspend fun relocateUser(userId: Int, congregation: Int?, type: String?): Result<String>

    suspend fun getUserList(request: GetUsersRequest): Result<List<User>>

    suspend fun emailNewPassword(request: EmailNewPasswordRequest): Result<String>

    suspend fun checkUsernameAvailability(username: String, userId: Int?): Result<String>

}
