package com.weatec.weatecportalv3.features.congregation_groups.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.DivisionAccess
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupContact
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupUser
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.congregation_groups.data.api.CreateGroupRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetUserGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupContactsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupUsersRequest
import com.weatec.weatecportalv3.features.system_rules.data.Rule

interface CongregationRepository {

    suspend fun getUserGroups(body: GetUserGroupsRequest): Result<PaginationResponse<List<CongregationGroup>>>

    suspend fun getGroupDetails(groupId: Int): Result<CongregationGroup>

    suspend fun updateGroup(params: CongregationGroup): Result<NoData>

    suspend fun deleteGroup(params: CongregationGroup): Result<NoData>

    suspend fun getGroupRules(groupId: Int): Result<List<Rule>>

    suspend fun getGroupUsers(groupId: Int): Result<List<GroupUser>>

    suspend fun getAllGroups(): Result<List<CongregationGroup>>

    suspend fun getGroupsFilter(body: GetCongregationGroupsRequest): Result<List<CongregationGroup>>

    suspend fun getGroupsWMRC(userId: Int): Result<List<CongregationGroup>>

    suspend fun getDivisionAccess(userInt: Int): Result<DivisionAccess>

    suspend fun getTempDivisionAccess(userInt: Int): Result<DivisionAccess>

    suspend fun getWmrcGroup(id: Int): Result<List<WmrcGroupData>>

    suspend fun createGroup(body: CreateGroupRequest): Result<NoData>

    suspend fun getGroupContacts(groupId: Int): Result<List<GroupContact>>

    suspend fun updateGroupContacts(params: UpdateGroupContactsRequest): Result<NoData>

    suspend fun getGroupUsersWithDeviceCount(groupId: Int): Result<List<GroupUser>>

    suspend fun updateGroupUsers(params: UpdateGroupUsersRequest): Result<NoData>

}