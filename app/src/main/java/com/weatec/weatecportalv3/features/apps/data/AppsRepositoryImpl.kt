package com.weatec.weatecportalv3.features.apps.data

import android.R.attr.bitmap
import android.R.attr.externalService
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.gson.Gson
import com.weatec.weatecportalv3.core.data.api.ExternalApiService
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.core.domain.repository.NetworkException
import com.weatec.weatecportalv3.features.apps.data.api.AppsService
import com.weatec.weatecportalv3.features.apps.data.api.CreateAppCategoryRequest
import com.weatec.weatecportalv3.features.apps.data.api.CreateAppGroupRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppGroupsRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppGuidelineCategoriesRequest
import com.weatec.weatecportalv3.core.data.api.GetImageBrowserlessRequest
import com.weatec.weatecportalv3.core.data.api.GetScrapeDataBrowserlessRequest
import com.weatec.weatecportalv3.core.data.api.ScrapeResponse
import com.weatec.weatecportalv3.features.apps.data.api.GetAppTrackViewUrlRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppUsageLengthRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppsInGroupRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetAppsRequest
import com.weatec.weatecportalv3.features.apps.data.api.GetInstallerSourcesRequest
import com.weatec.weatecportalv3.features.apps.data.api.UpdateAppGroupRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.apache.poi.hssf.usermodel.HeaderFooter.file
import java.io.ByteArrayOutputStream


class AppsRepositoryImpl(
    private val context: Context,
    private val service: AppsService,
    private val externalService: ExternalApiService
) : AppsRepository, BaseRepository(context = context) {

    override suspend fun getNewAppsCount(): Result<Int> {
        return getResult(
            apiCall = { service.getNewAppsCount() },
            mapper = {
                it.data.count
            })
    }

    override suspend fun getAppTrackViewUrl(appId: Int, params: GetAppTrackViewUrlRequest): Result<String?> {
        return getResult(
            apiCall = { service.getAppTrackViewUrl(appId,params) },
            mapper = {
                it.data.url
            })
    }

    override suspend fun assignAppToUser(app: App): Result<NoData> {
        return getResult(
            apiCall = { service.assignAppToUser(app) },
            mapper = {
                it.data
            })
    }

    override suspend fun getUserAssignedAppDetails(appId: Int): Result<App> {
        return getResult(
            apiCall = { service.getUserAssignedAppDetails(appId) },
            mapper = {
                it.data.firstOrNull() ?: App()
            })
    }

    override suspend fun getUserAssignedAppsList(params: GetAppsRequest): Result<PaginationResponse<List<App>>> {
        return getResult(
            apiCall = { service.getUserAssignedApps(params) },
            mapper = {
                it.data
            })
    }

    override suspend fun getAppUsageLength(params: GetAppUsageLengthRequest): Result<PaginationResponse<List<AppUsage>>> {
        return getResult(
            apiCall = { service.getAppUsageLength(params) },
            mapper = {
                it.data
            })
    }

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

    override suspend fun getAppTypes(): Result<List<AppType>> {
        return getResult(
            apiCall = { service.getAppTypes() },
            mapper = {
                it.data
            })
    }

    override suspend fun deleteApp(appId: Int): Result<NoData> {
        return getResult(
            apiCall = { service.deleteApp(appId) },
            mapper = {
                it.data
            })
    }

    override suspend fun deleteUserAssignedApp(appId: Int): Result<String> {
        return getResult(
            apiCall = { service.deleteUserAssignedApp(appId) },
            mapper = { it.message }
        )
    }

    override suspend fun ungroupApp(appId: Int): Result<NoData> {
        return getResult(
            apiCall = { service.ungroupApp(appId) },
            mapper = {
                it.data
            })
    }

    override suspend fun getUniqueNewApp(appId: Int): Result<App> {
        return getResult(
            apiCall = { service.getUniqueApp(appId) },
            mapper = {
                it.data
            })
    }

    override suspend fun categorizeNewApp(app: App): Result<NoData> {
        return getResult(
            apiCall = { service.categorizeNewApp(app.id ?: 0, app) },
            mapper = {
                it.data
            })
    }

    override suspend fun skipNewApp(appId: Int): Result<NoData> {
        return getResult(
            apiCall = { service.skipNewApp(appId) },
            mapper = {
                it.data
            })
    }

    override suspend fun getAllAppGroups(): Result<List<AppGroup>> {
        return getResult(
            apiCall = { service.getAllAppGroups() },
            mapper = {
                it.data
            })
    }

    override suspend fun getInstallerSources(params: GetInstallerSourcesRequest): Result<PaginationResponse<List<InstallerSource>>> {
        return getResult(
            apiCall = {
                service.getInstallerSources(
                    page = params.page,
                    perPage = params.perPage,
                    select = params.select,
                    globalSearch = params.globalSearch
                    /*params*/
                )
            },
            mapper = {
                it.data
            })
    }

    override suspend fun getAppInstallerSources(appId: Int): Result<List<InstallerSource>> {
        return getResult(
            apiCall = { service.getAppInstallerSources(appId) },
            mapper = {
                it.data.firstOrNull()?.sources ?: emptyList()
            })
    }

    override suspend fun getAllGuidelineCategories(): Result<List<AppGuidelineCategory>> {
        return getResult(
            apiCall = { service.getAllGuidelineCategories() },
            mapper = {
                it.data
            })
    }

    override suspend fun getGuidelineCategories(params: GetAppGuidelineCategoriesRequest): Result<PaginationResponse<List<AppGuidelineCategory>>> {
        return getResult(
            apiCall = { service.getGuidelineCategories(params) },
            mapper = {
                it.data
            })
    }

    override suspend fun updateGuidelineCategory(body: AppGuidelineCategory): Result<String> {
        return getResult(
            apiCall = { service.updateGuidelineCategory(categoryId = body.id ?: 0, body) },
            mapper = { it.message }
        )
    }

    override suspend fun deleteGuidelineCategory(id: Int): Result<String> {
        return getResult(
            apiCall = { service.deleteGuidelineCategory(categoryId = id) },
            mapper = { it.message }
        )
    }

    override suspend fun getCategoryTypes(): Result<List<String>> {
        return getResult(
            apiCall = { service.getCategoryTypes() },
            mapper = {
                it.data.values.toList()
            })
    }

    override suspend fun getAppDetails(appId: Int): Result<App> {
        return getResult(
            apiCall = { service.getAppDetails(appId) },
            mapper = {
                it.data.firstOrNull() ?: App()
            })
    }

    override suspend fun updateAppDetails(app: App): Result<NoData> {
        return getResult(
            apiCall = { service.updateAppDetails(app.id ?: 0, app) },
            mapper = {
                it.data
            })
    }

    override suspend fun createAppGroup(params: CreateAppGroupRequest): Result<NoData> {
        return getResult(
            apiCall = { service.createAppGroup(params) },
            mapper = { it.data }
        )
    }

    override suspend fun createAppCategory(params: CreateAppCategoryRequest): Result<NoData> {
        return getResult(
            apiCall = { service.createAppCategory(params) },
            mapper = { it.data }
        )
    }

    override suspend fun getSameCategoryApps(appId: Int): Result<List<App>> {
        return getResult(
            apiCall = { service.getSameCategoryApps(appId) },
            mapper = { it.data }
        )
    }

    override suspend fun getAppsInGroup(
        groupId: String,
        order: String,
        page: Int,
        appName: String?
    ): Result<PaginationResponse<List<App>>> {
        return getResult(
            apiCall = {
                service.getAppsInGroup(
                    body = GetAppsInGroupRequest(
                        appGroupId = groupId,
                        order = order,
                        page = page,
                        appName = appName
                    )
                )
            },
            mapper = { it.data }
        )
    }

    override suspend fun getAppGroupDetail(groupId: Int): Result<List<AppGroup>> {
        return getResult(
            apiCall = { service.getAppGroupDetail(groupId) },
            mapper = { it.data }
        )
    }

    override suspend fun updateAppGroup(groupId: Int, body: UpdateAppGroupRequest): Result<String> {
        return getResult(
            apiCall = { service.updateAppGroup(groupId, body) },
            mapper = { it.message }
        )
    }

    override suspend fun generateImageForApp(url: String): Result<Bitmap> {
        try {
            val response = externalService.generateImageForApp(
                "https://chrome.browserless.io/screenshot?token=1KkhBGRc7mZVsGR1f5e52ce9046681b6c38dbc934524c0fb1&blockAds&stealth&--user-data-dir=~/browserless-cache-userdata&--window-size=1200",
                GetImageBrowserlessRequest.create(url)
            )
            return Result.success(base64ToBitmap(response))
        } catch (exception: Exception) {
            val exp = handleException(exception = exception).let {
                NetworkException(
                    it.first, it.second, ""
                )
            }
            return Result.failure(exp)
        }
    }

    override suspend fun fetchScrapeDataForApp(url: String): Result<AppScrapeData> {
        try {
            val jsonString = externalService.getScrapeDataForApp(
                "https://chrome.browserless.io/scrape?token=1KkhBGRc7mZVsGR1f5e52ce9046681b6c38dbc934524c0fb1",
                GetScrapeDataBrowserlessRequest.create(url)
            )
            val gson = Gson()
            val response = gson.fromJson(jsonString, ScrapeResponse::class.java)
            return Result.success(AppScrapeData(extractTitle(response), description = extractMetaDescription(response)))
        } catch (exception: Exception) {
            val exp = handleException(exception = exception).let {
                NetworkException(
                    it.first, it.second, ""
                )
            }
            return Result.failure(exp)
        }
    }

    fun extractTitle(response: ScrapeResponse): String? {
        return response.data
            .firstOrNull { it.selector == "title" }
            ?.results
            ?.firstOrNull()
            ?.text
    }

    fun extractMetaDescription(response: ScrapeResponse): String? {
        return response.data
            .firstOrNull { it.selector == "meta[name='description']" }
            ?.results
            ?.firstOrNull()
            ?.attributes
            ?.firstOrNull { it.name == "content" }
            ?.value
    }

    override suspend fun uploadAppImage(appId: Int, image: Bitmap): Result<NoData> {

        val imagePart = bitmapToMultipart(image, "image")

        return getResult(
            apiCall = { service.uploadAppImage(appId, imagePart) },
            mapper = { it.data }
        )
    }

    fun bitmapToMultipart(bitmap: Bitmap, paramName: String, fileName: String = "app-image.jpg"): MultipartBody.Part {
        val bos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, bos)
        val bytes = bos.toByteArray()

        val requestBody = RequestBody.create("image/jpeg".toMediaType(), bytes)
        return MultipartBody.Part.createFormData(paramName, fileName, requestBody)
    }

    fun base64ToBitmap(base64Str: String): Bitmap {
        val bytes = Base64.decode(base64Str, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }
}