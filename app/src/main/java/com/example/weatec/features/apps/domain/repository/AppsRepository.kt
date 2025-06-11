package com.example.weatec.features.contacts.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppInfo
import com.example.weatec.features.apps.data.api.GetAppGroupsRequest
import com.example.weatec.features.apps.data.api.GetAppsRequest

interface AppsRepository {

    suspend fun getAppsList(params: GetAppsRequest): Result<PaginationResponse<List<AppInfo>>>

    suspend fun getAppGroups(params: GetAppGroupsRequest): Result<PaginationResponse<List<AppGroup>>>

}