package com.example.weatec.features.contacts.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.api.CreateAppGroupRequest
import com.example.weatec.features.apps.data.api.GetAppGroupsRequest
import com.example.weatec.features.apps.data.api.GetAppsRequest

interface AppsRepository {

    suspend fun getAppsList(params: GetAppsRequest): Result<PaginationResponse<List<App>>>

    suspend fun getAppGroups(params: GetAppGroupsRequest): Result<PaginationResponse<List<AppGroup>>>

    suspend fun getAppDetails(appId: Int): Result<App>

    suspend fun createAppGroup(params: CreateAppGroupRequest): Result<NoData>

}