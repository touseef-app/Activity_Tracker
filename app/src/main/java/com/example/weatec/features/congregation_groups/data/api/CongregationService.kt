package com.example.weatec.features.congregation_groups.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.GroupContact
import com.example.weatec.features.congregation_groups.data.WmrcGroupData
import com.example.weatec.features.system_rules.data.Rule
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CongregationService {

    @POST(EndPoint.GROUPS_FILTER)
    suspend fun getUserGroups(@Body body: GetUserGroupsRequest): Response<ApiResponse<PaginationResponse<List<CongregationGroup>>>>

    @GET(EndPoint.GET_ALL_GROUPS)
    suspend fun getAllGroups(): Response<ApiResponse<List<CongregationGroup>>>

    @POST(EndPoint.GROUPS_FILTER)
    suspend fun getGroupsFilter(
        @Body body: GetCongregationGroupsRequest
    ): Response<ApiResponse<List<CongregationGroup>>>

    @GET(EndPoint.WMRC_GROUP)
    suspend fun getWmrcGroup(
        @Path("id") id: Int
    ): Response<ApiResponse<List<WmrcGroupData>>>

    @POST(EndPoint.CREATE_GROUP)
    suspend fun createGroup(
        @Body body: CreateGroupRequest
    ): Response<ApiResponse<NoData>>

    @POST(EndPoint.GET_GROUP_CONTACTS)
    suspend fun getGroupContacts(
        @Path("group_id") groupId: Int
    ): Response<ApiResponse<List<GroupContact>>>

    @POST(EndPoint.UPDATE_GROUP_CONTACTS)
    suspend fun updateGroupContacts(
        @Path("group_id") groupId: Int,
        @Body body: UpdateGroupContactsRequest
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_GROUP_USERS_WITH_DEVICE_COUNT)
    suspend fun getGroupUsersWithDeviceCount(
        @Path("group_id") groupId: Int
    ): Response<ApiResponse<List<CongregationGroup>>>

    @GET(EndPoint.GET_GROUP_DETAILS)
    suspend fun getGroupDetails(
        @Path("group_id") groupId: Int
    ): Response<ApiResponse<List<CongregationGroup>>>

    @POST(EndPoint.GET_GROUP_DETAILS)
    suspend fun updateGroup(
        @Path("group_id") groupId: Int,
        @Body body: CongregationGroup
    ): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.GET_GROUP_DETAILS)
    suspend fun deleteGroup(
        @Path("group_id") groupId: Int
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_GROUP_RULES)
    suspend fun getGroupRules(
        @Path("group_id") groupId: Int
    ): Response<ApiResponse<List<GetGroupRulesResponse>>>

    @GET(EndPoint.GET_GROUP_USERS)
    suspend fun getGroupUsers(
        @Path("group_id") groupId: Int
    ): Response<ApiResponse<List<CongregationGroup>>>

    @POST(EndPoint.UPDATE_WMRC_GROUP)
    suspend fun updateGroupUsers(
        @Body body: UpdateGroupUsersRequest
    ): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val GET_ALL_GROUPS = "groups?pagination=false&order=asc&sort=name_tx"
        const val GROUPS_FILTER = "groups/filter"
        const val WMRC_GROUP = "groups/get_congregation_type/{id}"
        const val CREATE_GROUP = "groups"
        const val GET_GROUP_DETAILS = "groups/{group_id}"
        const val GET_GROUP_CONTACTS = "groups/get_groups_contacts/{group_id}"
        const val UPDATE_GROUP_CONTACTS = "groups/update_group_contacts/{group_id}"
        const val GET_GROUP_USERS_WITH_DEVICE_COUNT = "groups/get_groups_users_with_device_count/{group_id}"
        const val UPDATE_WMRC_GROUP = "users/update_wmrc_group"
        const val GET_GROUP_RULES = "groups/get_groups_rules/{group_id}"
        const val GET_GROUP_USERS = "groups/get_group_users/{group_id}"
    }
}