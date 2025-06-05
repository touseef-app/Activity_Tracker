package com.example.weatec.features.users.data.api

import com.example.weatec.core.data.StateData
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import com.example.weatec.features.users.data.ChurchDirectoryLogin
import com.example.weatec.features.users.data.RuleData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface UsersService {

    @POST(EndPoint.USERS_FILTER)
    suspend fun getUsers(
        @Body body: GetUsersRequest
    ): Response<ApiResponse<PaginationResponse<List<User>>>>

    @GET(EndPoint.ROLES)
    suspend fun getRoles(
        @Query("pagination") pagination : Boolean = false
    ): Response<ApiResponse<List<Role>>>

    @GET(EndPoint.GET_ALL_STATES)
    suspend fun getAllStates(): Response<ApiResponse<List<StateData>>>

    @POST(EndPoint.GROUPS_FILTER)
    suspend fun getGroupsFilter(
        @Body body: GroupFilterRequest
    ): Response<ApiResponse<List<GroupFilterData>>>

    @GET("${EndPoint.WMRC_GROUP}/{id}")
    suspend fun getWmrcGroup(
        @Path("id") id: Int
    ): Response<ApiResponse<List<WmrcGroupData>>>

    @POST(EndPoint.USERS)
    suspend fun addUser(
        @Body body: AddUserRequest
    ): Response<ApiResponse<NoData>>

    @POST(EndPoint.RULES)
    suspend fun getUserRules(
        @Body body: GetUserRulesRequest
    ): Response<ApiResponse<PaginationResponse<List<RuleData>>>>

    @POST(EndPoint.USER_DEVICE_TOKEN_FILTER)
    suspend fun getChurchDirectoryLogins(
        @Body body: ChurchLoginDirectoryRequest
    ): Response<ApiResponse<List<ChurchDirectoryLogin>>>

    @DELETE("${EndPoint.USER_DEVICE_TOKEN}/{id}")
    suspend fun deleteChurchDirectoryLogin(
        @Path("id") id: Int
    ): Response<ApiResponse<NoData>>

    @GET("${EndPoint.GET_USER_CONTACTS}/{user_id}")
    suspend fun getUserContacts(
        @Path("user_id") userId: Int,
        @Query("activ_yn") activeYN: String,
    ): Response<ApiResponse<PaginationResponse<List<UserContactData>>>>

    @POST(EndPoint.ADD_USER_CONTACT)
    suspend fun updateUserContact(
        @Body request: UpdateContactRequest,
    ): Response<ApiResponse<NoData>>

    @POST(EndPoint.REMOVE_USER_CONTACT)
    suspend fun removeUserContact(
        @Body request: RemoveContactRequest,
    ): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val USERS_FILTER = "users/filter"
        const val ROLES = "roles"
        const val GET_ALL_STATES = "get_all_states"
        const val GROUPS_FILTER = "groups/filter"
        const val WMRC_GROUP = "groups/get_congregation_type"
        const val USERS = "users"
        const val RULES = "rules/filter"
        const val USER_DEVICE_TOKEN_FILTER = "user_device_tokens/filter"
        const val USER_DEVICE_TOKEN = "user_device_tokens"
        const val GET_USER_CONTACTS = "users/get_user_contacts"
        const val ADD_USER_CONTACT = "users/add_contact"
        const val REMOVE_USER_CONTACT = "users/remove_contact"
    }
}