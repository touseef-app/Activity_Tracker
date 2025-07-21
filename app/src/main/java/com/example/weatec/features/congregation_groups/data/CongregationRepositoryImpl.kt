package com.example.weatec.features.congregation_groups.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.congregation_groups.data.api.CongregationService
import com.example.weatec.features.congregation_groups.data.api.CreateGroupRequest
import com.example.weatec.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.example.weatec.features.congregation_groups.data.api.UpdateGroupContactsRequest
import com.example.weatec.features.congregation_groups.data.api.UpdateGroupUsersRequest
import com.example.weatec.features.congregation_groups.domain.repository.CongregationRepository


class CongregationRepositoryImpl(
    private val context: Context,
    private val service: CongregationService
) : CongregationRepository, BaseRepository(context = context) {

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

    override suspend fun getGroupUsers(groupId: Int): Result<List<GroupUser>> {
        return getResult(
            apiCall = { service.getGroupUsers(groupId) },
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