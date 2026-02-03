package com.weatec.weatecportalv3.features.congregation_groups.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.congregation_groups.data.api.CongregationService
import com.weatec.weatecportalv3.features.congregation_groups.data.api.CreateGroupRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetUserGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupContactsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupUsersRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository
import com.weatec.weatecportalv3.features.system_rules.data.Rule


class CongregationRepositoryImpl(
    private val context: Context,
    private val service: CongregationService
) : CongregationRepository, BaseRepository(context = context) {

    override suspend fun getUserGroups(body: GetUserGroupsRequest): Result<PaginationResponse<List<CongregationGroup>>> {
        return getResult(
            apiCall = { service.getUserGroups(body) },
            mapper = { it.data }
        )
    }

    override suspend fun getGroupDetails(groupId: Int): Result<CongregationGroup> {
        return getResult(
            apiCall = { service.getGroupDetails(groupId) },
            mapper = { it.data.firstOrNull() ?: CongregationGroup() }
        )
    }

    override suspend fun updateGroup(params: CongregationGroup): Result<NoData> {
        return getResult(
            apiCall = { service.updateGroup(params.groupId ?: 0, params) },
            mapper = { it.data }
        )
    }

    override suspend fun deleteGroup(params: CongregationGroup): Result<NoData> {
        return getResult(
            apiCall = { service.deleteGroup(params.groupId ?: 0) },
            mapper = { it.data }
        )
    }

    override suspend fun getGroupRules(groupId: Int): Result<List<Rule>> {
        return getResult(
            apiCall = { service.getGroupRules(groupId) },
            mapper = { it.data.firstOrNull()?.rules ?: emptyList() }
        )
    }

    override suspend fun getGroupUsers(groupId: Int): Result<List<GroupUser>> {
        return getResult(
            apiCall = { service.getGroupUsers(groupId) },
            mapper = { it.data.firstOrNull()?.users ?: emptyList() }
        )
    }

    override suspend fun getAllGroups(): Result<List<CongregationGroup>> {
        return getResult(
            apiCall = { service.getAllGroups() },
            mapper = { it.data }
        )
    }

    override suspend fun getGroupsFilter(body: GetCongregationGroupsRequest): Result<List<CongregationGroup>> {
        return getResult(
            apiCall = { service.getGroupsFilter(body) },
            mapper = { it.data }
        )
    }

    override suspend fun getGroupsWMRC(userId: Int): Result<List<CongregationGroup>> {
        return getResult(
            apiCall = { service.getGroupsWmrc(userId) },
            mapper = { it.data }
        )
    }

    override suspend fun getDivisionAccess(userInt: Int): Result<DivisionAccess> {
        return getResult(
            apiCall = { service.getDivisionAccess(userInt) },
            mapper = { it.data }
        )
    }

    override suspend fun getTempDivisionAccess(userInt: Int): Result<DivisionAccess> {
        return getResult(
            apiCall = { service.getTempDivisionAccess(userInt) },
            mapper = { it.data }
        )
    }

    override suspend fun getWmrcGroup(id: Int): Result<List<WmrcGroupData>> {
        return getResult(
            apiCall = { service.getWmrcGroup(id) },
            mapper = { it.data }
        )
    }

    override suspend fun createGroup(body: CreateGroupRequest): Result<NoData> {
        return getResult(
            apiCall = { service.createGroup(body) },
            mapper = { it.data }
        )
    }

    override suspend fun getGroupContacts(groupId: Int): Result<List<GroupContact>> {
        return getResult(
            apiCall = { service.getGroupContacts(groupId) },
            mapper = { it.data }
        )
    }

    override suspend fun updateGroupContacts(params: UpdateGroupContactsRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updateGroupContacts(params.groupId, params) },
            mapper = { it.data }
        )
    }

    override suspend fun getGroupUsersWithDeviceCount(groupId: Int): Result<List<GroupUser>> {
        return getResult(
            apiCall = { service.getGroupUsersWithDeviceCount(groupId) },
            mapper = { it.data.firstOrNull()?.users ?: emptyList() }
        )
    }

    override suspend fun updateGroupUsers(params: UpdateGroupUsersRequest): Result<NoData> {
        return getResult(
            apiCall = { service.updateGroupUsers(params) },
            mapper = { it.data }
        )
    }
}