package com.example.weatec.features.users.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import retrofit2.Response
import retrofit2.http.Body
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

    @GET(EndPoint.CONTACTS)
    suspend fun getContacts(
        @Query("per_page") perPage : Int = 10,
        @Query("page") page : Int,
        @Query("order") order : String = "desc",
        @Query("select") select : String = "contact_id,name_tx,company_tx,email_tx,phone_tx,cell_tx,address_tx,city_tx,state_tx,zip_tx",
    ): Response<ApiResponse<PaginationResponse<List<Contact>>>>

    @POST(EndPoint.CONTACTS)
    suspend fun addNewContact(
        @Body body: Contact
    ): Response<ApiResponse<Contact>>

    private object EndPoint {
        const val USERS_FILTER = "users/filter"
        const val ROLES = "roles"
        const val GET_ALL_STATES = "get_all_states"
        const val GROUPS_FILTER = "groups/filter"
        const val WMRC_GROUP = "groups/get_congregation_type"
        const val CONTACTS = "contacts"
    }
}