package com.example.weatec.features.congregation_groups.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.GroupContact
import com.example.weatec.features.congregation_groups.data.GroupUser
import com.example.weatec.features.congregation_groups.data.WmrcGroupData
import com.example.weatec.features.congregation_groups.data.api.CreateGroupRequest
import com.example.weatec.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.example.weatec.features.congregation_groups.data.api.UpdateGroupContactsRequest
import com.example.weatec.features.congregation_groups.data.api.UpdateGroupUsersRequest

interface CongregationRepository {

    suspend fun getAllGroups(): Result<List<CongregationGroup>>

    suspend fun getGroupsFilter(body: GetCongregationGroupsRequest): Result<List<CongregationGroup>>

    suspend fun getWmrcGroup(id: Int): Result<List<WmrcGroupData>>

    suspend fun createGroup(body: CreateGroupRequest): Result<NoData>

    suspend fun getGroupContacts(groupId: Int): Result<List<GroupContact>>

    suspend fun updateGroupContacts(params: UpdateGroupContactsRequest): Result<NoData>

    suspend fun getGroupUsers(groupId: Int): Result<List<GroupUser>>

    suspend fun updateGroupUsers(params: UpdateGroupUsersRequest): Result<NoData>

}