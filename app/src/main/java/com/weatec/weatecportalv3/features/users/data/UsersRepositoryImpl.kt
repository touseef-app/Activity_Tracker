package com.weatec.weatecportalv3.features.users.data

import android.content.Context
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.users.data.api.AddUserRequest
import com.weatec.weatecportalv3.features.users.data.api.ChurchLoginDirectoryRequest
import com.weatec.weatecportalv3.features.users.data.api.GetUserRulesRequest
import com.weatec.weatecportalv3.features.users.data.api.GetUsersRequest
import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.features.users.data.api.RemoveContactRequest
import com.weatec.weatecportalv3.features.users.data.api.UpdateContactRequest
import com.weatec.weatecportalv3.features.users.data.api.UserContactData
import com.weatec.weatecportalv3.features.users.data.api.UsersService
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.features.users.data.api.EmailNewPasswordRequest
import com.weatec.weatecportalv3.features.users.data.api.LoginHistoryRequest
import com.weatec.weatecportalv3.features.users.data.api.LoginHistoryResponse
import com.weatec.weatecportalv3.features.users.data.api.RelocateUserRequest
import com.weatec.weatecportalv3.features.users.data.api.TempDivisionAccessResponse
import com.weatec.weatecportalv3.features.users.data.api.UpdateUserRequest
import com.weatec.weatecportalv3.features.users.data.api.UserDetails
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository
import kotlin.collections.orEmpty

class UsersRepositoryImpl(
    private val context: Context,
    private val usersService: UsersService
) : UsersRepository, BaseRepository(context = context) {

    override suspend fun getUsers(params: GetUsersRequest): Result<PaginationResponse<List<User>>> {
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

    override suspend fun addUser(request: AddUserRequest): Result<NoData> {
        return getResult(
            apiCall = { usersService.addUser(request) },
            mapper = { it.data }
        )
    }

    override suspend fun getUserRules(userId: Int,page: Int,perPage: Int): Result<PaginationResponse<List<RuleData>>> {
        return getResult(
            apiCall = { usersService.getUserRules(
                GetUserRulesRequest(
                    userId = userId,
                    page = page,
                    perPage = perPage
                )
            ) },
            mapper = { it.data }
        )
    }

    override suspend fun getChurchDirectoryLogins(
        userId: Int,
        order: String,
        pagination: String
    ): Result<List<ChurchDirectoryLogin>> {
        return getResult(
            apiCall = {
                usersService.getChurchDirectoryLogins(
                    ChurchLoginDirectoryRequest(
                        userId = userId,
                        order = order,
                        pagination = pagination
                    )
                )},
            mapper = { it.data }
        )
    }

    override suspend fun deleteChurchDirectoryLogin(userId: Int): Result<String> {
        return getResult(
            apiCall = { usersService.deleteChurchDirectoryLogin(userId) },
            mapper = { it.message }
        )
    }

    override suspend fun getUserContacts(userId: Int, activeYN: String): Result<PaginationResponse<Map<ContactCategory, Contact>>> {
        return getResult(
            apiCall = { usersService.getUserContacts(userId = userId, activeYN = activeYN) },
            mapper = { response ->
                val list = response.data.data.orEmpty()
                val mappedData = mapUserContactDataToCategoryContactMap(list)

                PaginationResponse(
                    currentPage = response.data.currentPage,
                    totalPages = response.data.totalPages,
                    data = mappedData
                )
            }
        )
    }

    override suspend fun updateUserContact(
        activeYN: String,
        contactId: Int,
        refContactTypeCd: String,
        userId: String
    ): Result<String> {
        return getResult(
            apiCall = {
                usersService.updateUserContact(
                    UpdateContactRequest(
                        activeYN = activeYN,
                        contactId = contactId,
                        refContactTypeCd = refContactTypeCd,
                        userId = userId
                    )
                )
            },
            mapper = { it.message }
        )
    }

    override suspend fun removeUserContact(
        contactId: Int,
        refContactTypeCd: String,
        userId: String
    ): Result<String> {
        return getResult(
            apiCall = {
                usersService.removeUserContact(
                    RemoveContactRequest(
                        contactId = contactId,
                        refContactTypeCd = refContactTypeCd,
                        userId = userId
                    )
                )
            },
            mapper = { it.message }
        )
    }

    override suspend fun getLoginHistory(
        pagination: String,
        userId: String
    ): Result<List<LoginHistoryResponse>> {
        return getResult(
            apiCall = { usersService.getLoginHistory(LoginHistoryRequest(pagination, userId))},
            mapper = { it.data }
        )
    }

    override suspend fun getTempDivision(userId: Int): Result<List<TempDivisionAccessResponse>> {
        return getResult(
            apiCall = { usersService.getTempDivision(userId = userId)},
            mapper = { it.data }
        )
    }

    override suspend fun getUserDetail(userId: Int, primaryCongregation: String): Result<List<UserDetails>> {
        return getResult(
            apiCall = { usersService.getUserDetail(userId = userId, primaryCongregation = primaryCongregation) },
            mapper = { it.data }
        )
    }

    override suspend fun getCongregationType(
        groupId: Int,
        userId: Int
    ): Result<List<WmrcGroupData>> {
        return getResult(
            apiCall = { usersService.getCongregationType(groupId = groupId, userId = userId) },
            mapper = { it.data }
        )
    }

    override suspend fun updateUser(userId: Int, body: UpdateUserRequest): Result<String> {
        return getResult(
            apiCall = { usersService.updateUser(userId = userId, body = body) },
            mapper = { it.message }
        )
    }

    override suspend fun deleteUser(userId: Int): Result<String> {
        return getResult(
            apiCall = { usersService.deleteUser(userId = userId) },
            mapper = { it.message }
        )
    }

    override suspend fun relocateUser(userId: Int, congregation: Int?, type: String?): Result<String> {
        return getResult(
            apiCall = { usersService.relocateUser(
                userId = userId,
                body = RelocateUserRequest(
                    congregation = congregation,
                    type = type,
                )
            )},
            mapper = { it.message }
        )
    }

    override suspend fun getUserList(request: GetUsersRequest): Result<List<User>> {
        return getResult(
            apiCall = { usersService.getUsersList(request) },
            mapper = { it.data }
        )
    }

    override suspend fun emailNewPassword(request: EmailNewPasswordRequest): Result<String> {
        return getResult(
            apiCall = { usersService.emailNewPassword(request.userId,request) },
            mapper = { it.message }
        )
    }

    override suspend fun checkUsernameAvailability(
        username: String,
        userId: Int?
    ): Result<String> {
        return getResult(
            apiCall = { usersService.checkUsernameAvailability(username, userId) },
            mapper = { it.message }
        )
    }

    private fun mapUserContactDataToCategoryContactMap(
        userContacts: List<UserContactData>
    ): Map<ContactCategory, Contact> {
        // First, build a map from apiName -> UserContactData
        val contactMapByApiName = userContacts.associateBy { it.refContactType?.trim()?.uppercase() }

        return ContactCategory.entries.associateWith { category ->
            val userContactData = contactMapByApiName[category.apiName]
            (userContactData?.contactList?.firstOrNull() ?: Contact()).copy(
                contactLinkId = userContactData?.usersList?.firstOrNull()?.contactLinkId
            )
        }
    }

}