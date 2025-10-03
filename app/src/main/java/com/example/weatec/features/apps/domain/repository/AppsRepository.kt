package com.example.weatec.features.apps.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.AppType
import com.example.weatec.features.apps.data.AppUsage
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.data.api.CreateAppCategoryRequest
import com.example.weatec.features.apps.data.api.CreateAppGroupRequest
import com.example.weatec.features.apps.data.api.GetAppGroupsRequest
import com.example.weatec.features.apps.data.api.GetAppGuidelineCategoriesRequest
import com.example.weatec.features.apps.data.api.GetAppUsageLengthRequest
import com.example.weatec.features.apps.data.api.GetAppsRequest
import com.example.weatec.features.apps.data.api.GetInstallerSourcesRequest
import com.example.weatec.features.apps.data.api.UpdateAppGroupRequest
import retrofit2.http.Body

interface AppsRepository {

    suspend fun getUserAssignedAppDetails(appId: Int): Result<App>

    suspend fun getUserAssignedAppsList(params: GetAppsRequest): Result<PaginationResponse<List<App>>>

    suspend fun assignAppToUser(app: App): Result<NoData>

    suspend fun getAppsList(params: GetAppsRequest): Result<PaginationResponse<List<App>>>

    suspend fun getAppUsageLength(params: GetAppUsageLengthRequest): Result<PaginationResponse<List<AppUsage>>>

    suspend fun getAppGroups(params: GetAppGroupsRequest): Result<PaginationResponse<List<AppGroup>>>

    suspend fun getAppTypes(): Result<List<AppType>>

    suspend fun getAllAppGroups(): Result<List<AppGroup>>

    suspend fun getInstallerSources(params: GetInstallerSourcesRequest): Result<PaginationResponse<List<InstallerSource>>>

    suspend fun getAppInstallerSources(appId: Int): Result<List<InstallerSource>>

    suspend fun getGuidelineCategories(params: GetAppGuidelineCategoriesRequest): Result<PaginationResponse<List<AppGuidelineCategory>>>

    suspend fun updateGuidelineCategory(body: AppGuidelineCategory): Result<String>

    suspend fun deleteGuidelineCategory(id: Int): Result<String>

    suspend fun getAllGuidelineCategories(): Result<List<AppGuidelineCategory>>

    suspend fun getCategoryTypes(): Result<List<String>>

    suspend fun getAppDetails(appId: Int): Result<App>

    suspend fun getUniqueNewApp(appId: Int): Result<App>

    suspend fun skipNewApp(appId: Int): Result<NoData>

    suspend fun categorizeNewApp(app: App): Result<NoData>

    suspend fun deleteApp(appId: Int): Result<NoData>

    suspend fun ungroupApp(appId: Int): Result<NoData>

    suspend fun updateAppDetails(app: App): Result<NoData>

    suspend fun createAppGroup(params: CreateAppGroupRequest): Result<NoData>

    suspend fun createAppCategory(params: CreateAppCategoryRequest): Result<NoData>

    suspend fun getSameCategoryApps(appId: Int): Result<List<App>>

    suspend fun getAppsInGroup(groupId: String, order: String, page: Int, appName: String?): Result<PaginationResponse<List<App>>>

    suspend fun getAppGroupDetail(groupId: Int): Result<List<AppGroup>>

    suspend fun updateAppGroup(groupId: Int, body: UpdateAppGroupRequest): Result<String>

}