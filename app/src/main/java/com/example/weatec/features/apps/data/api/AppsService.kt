package com.example.weatec.features.apps.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppCategorization
import com.example.weatec.features.apps.data.AppDeviceCategory
import com.example.weatec.features.apps.data.AppGroup
import retrofit2.Response
import retrofit2.http.Body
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

    @GET(EndPoint.GET_APP_DETAILS)
    suspend fun getAppDetails(@Path("app_id") appId: Int): Response<ApiResponse<List<App>>>

    @POST(EndPoint.CREATE_APP_GROUP)
    suspend fun createAppGroup( @Body body: CreateAppGroupRequest): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val GET_APPS = "app_list/filter"
        const val GET_APP_GROUPS = "app_groups/filter"
        const val GET_APP_DETAILS = "app_list/get_app_data/{app_id}"
        const val CREATE_APP_GROUP = "app_groups"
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
                            phone = AppDeviceCategory(appTypeName = "Private", categoryName = "Test"),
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

    override suspend fun createAppGroup(body: CreateAppGroupRequest): Response<ApiResponse<NoData>> {
        TODO("Not yet implemented")
    }

}