package com.weatec.weatecportalv3.features.users.data.api

import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.users.data.ChurchDirectoryLogin
import com.weatec.weatecportalv3.features.users.data.RuleData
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

    @POST(EndPoint.GET_LOGIN_HISTORY)
    suspend fun getLoginHistory(
        @Body request: LoginHistoryRequest,
    ): Response<ApiResponse<List<LoginHistoryResponse>>>

    @GET(EndPoint.GET_TEMP_DIVISION)
    suspend fun getTempDivision(
        @Path("user_id") userId: Int
    ): Response<ApiResponse<List<TempDivisionAccessResponse>>>

    @GET(EndPoint.GET_USER_DETAIL)
    suspend fun getUserDetail(
        @Path("user_id") userId: Int,
        @Query("primary_congregation") primaryCongregation: String
    ): Response<ApiResponse<List<UserDetails>>>

    @GET(EndPoint.GET_CONGREGATION_TYPE)
    suspend fun getCongregationType(
        @Path("group_id") groupId: Int,
        @Query("user_id") userId: Int
    ): Response<ApiResponse<List<WmrcGroupData>>>

    @POST(EndPoint.UPDATE_USER)
    suspend fun updateUser(
        @Path("user_id") userId: Int,
        @Body body: UpdateUserRequest
    ): Response<ApiResponse<NoData>>

    @POST(EndPoint.DELETE_USER)
    suspend fun deleteUser(
        @Path("user_id") userId: Int,
    ): Response<ApiResponse<NoData>>

    @POST(EndPoint.RELOCATE_USER)
    suspend fun relocateUser(
        @Path("user_id") userId: Int,
        @Body body: RelocateUserRequest
    ): Response<ApiResponse<NoData>>

    @POST(EndPoint.USERS_FILTER)
    suspend fun getUsersList(@Body body: GetUsersRequest): Response<ApiResponse<List<User>>>

    @POST(EndPoint.EMAIL_NEW_PASSWORD)
    suspend fun emailNewPassword(
        @Path("user_id") userId: Int,
        @Body body: EmailNewPasswordRequest): Response<ApiResponse<NoData>>

    @GET(EndPoint.CHECK_USERNAME_AVAILABILITY)
    suspend fun checkUsernameAvailability(
        @Query("username_tx") userName: String,
        @Query("User_id") userId: Int?): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val USERS_FILTER = "users/filter"
        const val ROLES = "roles"
        const val GET_ALL_STATES = "get_all_states"
        const val USERS = "users"
        const val RULES = "rules/filter"
        const val USER_DEVICE_TOKEN_FILTER = "user_device_tokens/filter"
        const val USER_DEVICE_TOKEN = "user_device_tokens"
        const val GET_USER_CONTACTS = "users/get_user_contacts"
        const val ADD_USER_CONTACT = "users/add_contact"
        const val REMOVE_USER_CONTACT = "users/remove_contact"
        const val GET_LOGIN_HISTORY = "history/filter"
        const val GET_TEMP_DIVISION = "users/get_temp_division/{user_id}"
        const val GET_USER_DETAIL = "users/get_groups/{user_id}"
        const val GET_CONGREGATION_TYPE = "groups/get_congregation_type/{group_id}"
        const val UPDATE_USER = "users/{user_id}"
        const val DELETE_USER = "users/delete/{user_id}"
        const val RELOCATE_USER = "users/relocate_user/{user_id}"
        const val EMAIL_NEW_PASSWORD = "users/email_new_password/{user_id}"
        const val CHECK_USERNAME_AVAILABILITY = "users/check_username_availability"
    }
}