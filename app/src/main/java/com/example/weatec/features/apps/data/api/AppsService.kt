package com.example.weatec.features.apps.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppCategorization
import com.example.weatec.features.apps.data.AppDeviceCategory
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.data.AppType
import com.example.weatec.features.apps.data.InstallerSource
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface AppsService {

    @POST(EndPoint.GET_APPS)
    suspend fun getApps(
        @Body body: GetAppsRequest
    ): Response<ApiResponse<PaginationResponse<List<App>>>>

    @POST(EndPoint.GET_APP_GROUPS)
    suspend fun getAppGroups(
        @Body body: GetAppGroupsRequest
    ): Response<ApiResponse<PaginationResponse<List<AppGroup>>>>

    @GET(EndPoint.GET_ALL_APP_GROUPS)
    suspend fun getAllAppGroups(): Response<ApiResponse<List<AppGroup>>>

    @GET(EndPoint.GET_INSTALLER_SOURCES)
    suspend fun getInstallerSources(/*@Body body: GetInstallerSourcesRequest*/): Response<ApiResponse<PaginationResponse<List<InstallerSource>>>>

    @GET(EndPoint.GET_APP_INSTALLER_SOURCES)
    suspend fun getAppInstallerSources(@Path("app_id") appId: Int): Response<ApiResponse<List<GetAppInstallerSourcesResponse>>>

    @GET(EndPoint.GET_APP_DETAILS)
    suspend fun getAppDetails(@Path("app_id") appId: Int): Response<ApiResponse<List<App>>>

    @POST(EndPoint.UPDATE_APP_DETAILS)
    suspend fun updateAppDetails(@Path("app_id") appId: Int, @Body body: App): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.DELETE_APP)
    suspend fun deleteApp(@Path("app_id") appId: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.CREATE_APP_GROUP)
    suspend fun createAppGroup(@Body body: CreateAppGroupRequest): Response<ApiResponse<NoData>>

    @POST(EndPoint.GET_GUIDELINE_CATEGORIES)
    suspend fun getGuidelineCategories(@Body body: GetAppGuidelineCategoriesRequest): Response<ApiResponse<PaginationResponse<List<AppGuidelineCategory>>>>

    @GET(EndPoint.GET_ALL_GUIDELINE_CATEGORIES)
    suspend fun getAllGuidelineCategories(): Response<ApiResponse<List<AppGuidelineCategory>>>

    @GET(EndPoint.GET_CATEGORY_LEVELS)
    suspend fun getCategoryLevels(): Response<ApiResponse<List<AppCategoryLevel>>>

    @GET(EndPoint.GET_APP_CATEGORY_TYPES)
    suspend fun getCategoryTypes(): Response<ApiResponse<Map<String,String>>>

    @POST(EndPoint.CREATE_APP_CATEGORY)
    suspend fun createAppCategory(@Body body: CreateAppCategoryRequest): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_SAME_CATEGORY_APPS)
    suspend fun getSameCategoryApps(@Path("app_id") appId: Int): Response<ApiResponse<List<App>>>

    @GET(EndPoint.GET_APP_TYPES)
    suspend fun getAppTypes(): Response<ApiResponse<List<AppType>>>

    private object EndPoint {
        const val GET_APP_TYPES = "app_types?pagination=false"
        const val GET_APPS = "app_list/filter"
        const val GET_APP_GROUPS = "app_groups/filter"
        const val GET_ALL_APP_GROUPS = "app_groups?order=desc&pagination=false"
        const val GET_APP_DETAILS = "app_list/get_app_data/{app_id}"
        const val UPDATE_APP_DETAILS = "app_list/{app_id}"
        const val DELETE_APP = "app_list/{app_id}"
        const val CREATE_APP_GROUP = "app_groups"
        const val GET_INSTALLER_SOURCES = "installer_source?per_page=100&page=1"
        const val GET_APP_INSTALLER_SOURCES = "app_list/get_app_installer_source/{app_id}"
        const val GET_GUIDELINE_CATEGORIES = "guidelines_category/filter"
        const val GET_ALL_GUIDELINE_CATEGORIES = "guidelines_category?pagination=false"
        const val GET_CATEGORY_LEVELS = "category_levels?pagination=false"
        const val GET_APP_CATEGORY_TYPES = "app_category_types?pagination=false"
        const val CREATE_APP_CATEGORY = "guidelines_category"
        const val GET_SAME_CATEGORY_APPS = "app_list/get_same_category_apps/{app_id}"
    }
}

class AppsServiceStub : AppsService {
    override suspend fun getApps(body: GetAppsRequest): Response<ApiResponse<PaginationResponse<List<App>>>> {
        return Response.success(
            ApiResponse<PaginationResponse<List<App>>>(
                data = PaginationResponse<List<App>>(
                    data = listOf(
                        App(),
                    )
                ),
                status = "200",
                message = "asdasda",
            )
        )
    }

    override suspend fun getAppGroups(body: GetAppGroupsRequest): Response<ApiResponse<PaginationResponse<List<AppGroup>>>> {
        return Response.success(
            ApiResponse<PaginationResponse<List<AppGroup>>>(
                data = PaginationResponse<List<AppGroup>>(
                    data = listOf(
                        AppGroup(),
                    )
                ),
                status = "200",
                message = "asdasda",
            )
        )
    }

    override suspend fun getAllAppGroups(): Response<ApiResponse<List<AppGroup>>> {
        return Response.success(
            ApiResponse<List<AppGroup>>(
                data = listOf(
                    AppGroup(),
                ),
                status = "200",
                message = "asdasda",
            )
        )
    }

    override suspend fun getInstallerSources(/*body: GetInstallerSourcesRequest*/): Response<ApiResponse<PaginationResponse<List<InstallerSource>>>> {
        TODO("Not yet implemented")
    }

    override suspend fun getAppInstallerSources(appId: Int): Response<ApiResponse<List<GetAppInstallerSourcesResponse>>> {
        TODO("Not yet implemented")
    }

    override suspend fun getAppDetails(appId: Int): Response<ApiResponse<List<App>>> {
        return Response.success(
            ApiResponse<List<App>>(
                data = listOf(
                    App(
                        categorization = AppCategorization(
                            otherDevice = AppDeviceCategory(
                                appTypeName = "Private",
                                categoryLevel = "Green",
                                manualScoreNr = "12",
                                categoryName = "Test"
                            ),
                            phone = AppDeviceCategory(
                                appTypeName = "Private",
                                categoryName = "Test"
                            ),
//                            mdmDevice = AppDeviceCategory(appTypeName = "Private"),
//                            otherMdmDevice = AppDeviceCategory(appTypeName = "Private"),
                            sameScoring = true,
                            sameScoringMDM = true,
                            sameScoringOtherMDM = true
                        )
                    )
                ),
                status = "200",
                message = "asdasda",
            )
        )
    }

    override suspend fun updateAppDetails(
        appId: Int,
        body: App
    ): Response<ApiResponse<NoData>> {
        TODO("Not yet implemented")
    }

    override suspend fun deleteApp(appId: Int): Response<ApiResponse<NoData>> {
        TODO("Not yet implemented")
    }

    override suspend fun createAppGroup(body: CreateAppGroupRequest): Response<ApiResponse<NoData>> {
        TODO("Not yet implemented")
    }

    override suspend fun getGuidelineCategories(body: GetAppGuidelineCategoriesRequest): Response<ApiResponse<PaginationResponse<List<AppGuidelineCategory>>>> {
        TODO("Not yet implemented")
    }

    override suspend fun getAllGuidelineCategories(): Response<ApiResponse<List<AppGuidelineCategory>>> {
        TODO("Not yet implemented")
    }

    override suspend fun getCategoryLevels(): Response<ApiResponse<List<AppCategoryLevel>>> {
        TODO("Not yet implemented")
    }

    override suspend fun getCategoryTypes(): Response<ApiResponse<Map<String, String>>> {
        TODO("Not yet implemented")
    }

    override suspend fun createAppCategory(body: CreateAppCategoryRequest): Response<ApiResponse<NoData>> {
        TODO("Not yet implemented")
    }

    override suspend fun getSameCategoryApps(appId: Int): Response<ApiResponse<List<App>>> {
        TODO("Not yet implemented")
    }

    override suspend fun getAppTypes(): Response<ApiResponse<List<AppType>>> {
        TODO("Not yet implemented")
    }

}