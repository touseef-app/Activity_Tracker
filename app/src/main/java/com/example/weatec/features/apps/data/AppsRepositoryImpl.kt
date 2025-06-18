package com.example.weatec.features.apps.data

import android.content.Context
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.apps.data.api.AppsService
import com.example.weatec.features.apps.data.api.CreateAppGroupRequest
import com.example.weatec.features.apps.data.api.GetAppGroupsRequest
import com.example.weatec.features.apps.data.api.GetAppsRequest
import com.example.weatec.features.contacts.domain.repository.AppsRepository


class AppsRepositoryImpl(
    private val context: Context,
    private val service: AppsService
) : AppsRepository, BaseRepository(context = context) {

    override suspend fun getAppsList(params: GetAppsRequest): Result<PaginationResponse<List<App>>> {
        return getResult(
            apiCall = { service.getApps(params) },
            mapper = {
                it.data
            })
    }

    override suspend fun getAppGroups(params: GetAppGroupsRequest): Result<PaginationResponse<List<AppGroup>>> {
        return getResult(
            apiCall = { service.getAppGroups(params) },
            mapper = {
                it.data
            })
    }

    override suspend fun getAppDetails(appId: Int): Result<App> {
        return getResult(
            apiCall = { service.getAppDetails(appId) },
            mapper = {
                it.data.firstOrNull() ?: App()
            })
    }

    override suspend fun createAppGroup(params: CreateAppGroupRequest): Result<NoData> {
        return getResult(
            apiCall = { service.createAppGroup(params) },
            mapper = { it.data }
        )
    }
}