package com.weatec.weatecportalv3.features.apps.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.apps.data.AppUsage
import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query


interface AppsService {

    @POST(EndPoint.GET_APPS)
    suspend fun getApps(
        @Body body: GetAppsRequest
    ): Response<ApiResponse<PaginationResponse<List<App>>>>

    @POST(EndPoint.GET_USER_ASSIGNED_APPS)
    suspend fun getUserAssignedApps(
        @Body body: GetAppsRequest
    ): Response<ApiResponse<PaginationResponse<List<App>>>>

    @GET(EndPoint.GET_USER_ASSIGNED_APP_DETAILS)
    suspend fun getUserAssignedAppDetails(@Path("app_id") appId: Int): Response<ApiResponse<List<App>>>

    @POST(EndPoint.ASSIGN_APP_TO_USER)
    suspend fun assignAppToUser(@Body body: App): Response<ApiResponse<NoData>>

    @POST(EndPoint.GET_APP_GROUPS)
    suspend fun getAppGroups(
        @Body body: GetAppGroupsRequest
    ): Response<ApiResponse<PaginationResponse<List<AppGroup>>>>

    @GET(EndPoint.GET_ALL_APP_GROUPS)
    suspend fun getAllAppGroups(): Response<ApiResponse<List<AppGroup>>>

    @GET(EndPoint.GET_INSTALLER_SOURCES)
    suspend fun getInstallerSources(
    @Query("page") page: Int? = null,
    @Query("per_page") perPage: Int? = null,
    @Query("select", encoded = true) select: String? = null,
    @Query("global_search") globalSearch: String? = null,
    /*@Body body: GetInstallerSourcesRequest*/): Response<ApiResponse<PaginationResponse<List<InstallerSource>>>>

    @GET(EndPoint.GET_APP_INSTALLER_SOURCES)
    suspend fun getAppInstallerSources(@Path("app_id") appId: Int): Response<ApiResponse<List<GetAppInstallerSourcesResponse>>>

    @GET(EndPoint.GET_APP_DETAILS)
    suspend fun getAppDetails(@Path("app_id") appId: Int): Response<ApiResponse<List<App>>>

    @POST(EndPoint.UPDATE_APP_DETAILS)
    suspend fun updateAppDetails(@Path("app_id") appId: Int, @Body body: App): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.DELETE_APP)
    suspend fun deleteApp(@Path("app_id") appId: Int): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.DELETE_USER_ASSIGNED_APP)
    suspend fun deleteUserAssignedApp(@Path("app_id") appId: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.APP_GROUPS)
    suspend fun createAppGroup(@Body body: CreateAppGroupRequest): Response<ApiResponse<NoData>>

    @POST(EndPoint.GET_GUIDELINE_CATEGORIES)
    suspend fun getGuidelineCategories(@Body body: GetAppGuidelineCategoriesRequest): Response<ApiResponse<PaginationResponse<List<AppGuidelineCategory>>>>

    @POST(EndPoint.UPDATE_GUIDELINE_CATEGORY)
    suspend fun updateGuidelineCategory(
        @Path("category_id") categoryId : Int,
        @Body body: AppGuidelineCategory
    ): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.UPDATE_GUIDELINE_CATEGORY)
    suspend fun deleteGuidelineCategory(@Path("category_id") categoryId : Int): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_ALL_GUIDELINE_CATEGORIES)
    suspend fun getAllGuidelineCategories(): Response<ApiResponse<List<AppGuidelineCategory>>>

    @GET(EndPoint.GET_APP_CATEGORY_TYPES)
    suspend fun getCategoryTypes(): Response<ApiResponse<Map<String, String>>>

    @POST(EndPoint.CREATE_APP_CATEGORY)
    suspend fun createAppCategory(@Body body: CreateAppCategoryRequest): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_SAME_CATEGORY_APPS)
    suspend fun getSameCategoryApps(@Path("app_id") appId: Int): Response<ApiResponse<List<App>>>

    @GET(EndPoint.GET_APP_TYPES)
    suspend fun getAppTypes(): Response<ApiResponse<List<AppType>>>

    @PUT(EndPoint.UNGROUP_APP)
    suspend fun ungroupApp(@Path("app_id") appId: Int): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_UNIQUE_NEW_APP)
    suspend fun getUniqueApp(@Path("app_id") appId: Int = 0): Response<ApiResponse<App>>

    @POST(EndPoint.SKIP_NEW_APP)
    suspend fun skipNewApp(@Path("app_id") appId: Int): Response<ApiResponse<NoData>>

    @POST(EndPoint.CATEGORIZE_NEW_APP)
    suspend fun categorizeNewApp(@Path("app_id") appId: Int, @Body body: App): Response<ApiResponse<NoData>>

    @POST(EndPoint.GET_APPS)
    suspend fun getAppsInGroup(@Body body: GetAppsInGroupRequest): Response<ApiResponse<PaginationResponse<List<App>>>>

    @GET(EndPoint.APP_GROUP)
    suspend fun getAppGroupDetail(@Path("group_id") groupId: Int): Response<ApiResponse<List<AppGroup>>>

    @POST(EndPoint.APP_GROUP)
    suspend fun updateAppGroup(@Path("group_id") groupId: Int, @Body body: UpdateAppGroupRequest): Response<ApiResponse<NoData>>

    @POST(EndPoint.APP_USAGE_LENGTH)
    suspend fun getAppUsageLength(@Body body: GetAppUsageLengthRequest): Response<ApiResponse<PaginationResponse<List<AppUsage>>>>

    @GET(EndPoint.GET_NEW_APPS_COUNT)
    suspend fun getNewAppsCount(): Response<ApiResponse<GetNewAppsCountResponse>>

    @Multipart
    @POST(EndPoint.UPLOAD_APP_IMAGE)
    suspend fun uploadAppImage(@Path("app_id") appId: Int, @Part image: MultipartBody.Part,): Response<ApiResponse<NoData>>

    @POST(EndPoint.GET_TRACK_VIEW_URL)
    suspend fun getAppTrackViewUrl(@Path("app_id") appId: Int, @Body body: GetAppTrackViewUrlRequest): Response<ApiResponse<GetAppTrackViewUrlResponse>>

    private object EndPoint {
        const val ASSIGN_APP_TO_USER = "app_list_user"
        const val GET_USER_ASSIGNED_APP_DETAILS = "app_list_user/{app_id}"
        const val GET_USER_ASSIGNED_APPS = "app_list_user/filter"
        const val CATEGORIZE_NEW_APP = "app_list/categorize_new_app/{app_id}"
        const val SKIP_NEW_APP = "app_list/skip_new_app/{app_id}"
        const val GET_UNIQUE_NEW_APP = "app_list/get_unique_new_app/{app_id}"
        const val GET_APP_TYPES = "app_types?pagination=false"
        const val GET_APPS = "app_list/filter"
        const val GET_APP_GROUPS = "app_groups/filter"
        const val GET_ALL_APP_GROUPS = "app_groups?order=desc&pagination=false"
        const val GET_APP_DETAILS = "app_list/get_app_data/{app_id}"
        const val UPDATE_APP_DETAILS = "app_list/{app_id}"
        const val DELETE_APP = "app_list/{app_id}"
        const val DELETE_USER_ASSIGNED_APP = "app_list_user/{app_id}"
        const val UNGROUP_APP = "app_list/remove_app/{app_id}"
        const val APP_GROUPS = "app_groups"
//        const val GET_INSTALLER_SOURCES = "installer_source?per_page=100&page=1"
        const val GET_INSTALLER_SOURCES = "installer_source"
        const val GET_APP_INSTALLER_SOURCES = "app_list/get_app_installer_source/{app_id}"
        const val GET_GUIDELINE_CATEGORIES = "guidelines_category/filter"
        const val UPDATE_GUIDELINE_CATEGORY = "guidelines_category/{category_id}"
        const val GET_ALL_GUIDELINE_CATEGORIES = "guidelines_category?pagination=false"
        const val GET_APP_CATEGORY_TYPES = "app_category_types?pagination=false"
        const val CREATE_APP_CATEGORY = "guidelines_category"
        const val GET_SAME_CATEGORY_APPS = "app_list/get_same_category_apps/{app_id}"
        const val APP_GROUP = "app_groups/{group_id}"
        const val APP_USAGE_LENGTH = "app_usage_length/filter"
        const val GET_NEW_APPS_COUNT = "app_list/get_new_app_count"
        const val UPLOAD_APP_IMAGE = "app_list/upload_app_image/{app_id}"
        const val GET_TRACK_VIEW_URL = "app_list/get_trackview_url/{app_id}"
    }
}