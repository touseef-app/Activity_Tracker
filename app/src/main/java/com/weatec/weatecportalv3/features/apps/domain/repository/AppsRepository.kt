package com.weatec.weatecportalv3.features.apps.domain.repository

import android.graphics.Bitmap
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.AppScrapeData
import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.apps.data.AppUsage
import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.weatec.weatecportalv3.features.apps.data.api.CreateAppCategoryRequest
import com.weatec.weatecportalv3.features.apps.data.api.CreateAppGroupRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppGroupsRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppGuidelineCategoriesRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppTrackViewUrlRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppUsageLengthRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppsRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetInstallerSourcesRequest
import com.weatec.weatecportalv3.features.apps.data.api.UpdateAppGroupRequest

interface AppsRepository {

    suspend fun getNewAppsCount(): Result<Int>

    suspend fun getAppTrackViewUrl(appId: Int, params: GetAppTrackViewUrlRequest): Result<String?>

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

    suspend fun deleteUserAssignedApp(appId: Int): Result<String>

    suspend fun ungroupApp(appId: Int): Result<NoData>

    suspend fun updateAppDetails(app: App): Result<NoData>

    suspend fun createAppGroup(params: CreateAppGroupRequest): Result<NoData>

    suspend fun createAppCategory(params: CreateAppCategoryRequest): Result<NoData>

    suspend fun getSameCategoryApps(appId: Int): Result<List<App>>

    suspend fun getAppsInGroup(groupId: String, order: String, page: Int, appName: String?): Result<PaginationResponse<List<App>>>

    suspend fun getAppGroupDetail(groupId: Int): Result<List<AppGroup>>

    suspend fun updateAppGroup(groupId: Int, body: UpdateAppGroupRequest): Result<String>

    suspend fun generateImageForApp(url: String): Result<Bitmap>

    suspend fun uploadAppImage(appId: Int, image: Bitmap): Result<NoData>

    suspend fun fetchScrapeDataForApp(url: String): Result<AppScrapeData>

}