package com.weatec.weatecportalv3.features.my_account.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.data.DropdownItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MyAccountService {

    @GET(EndPoint.GET_USER_DETAILS)
    suspend fun getUserDetails(
        @Path("user_id") userId: Int
    ): Response<ApiResponse<List<User>>>

    @GET(EndPoint.GET_BILL_TYPES)
    suspend fun getBillTypes(): Response<ApiResponse<List<DropdownItem>>>

    @GET(EndPoint.GET_MY_CONTACTS)
    suspend fun getMyContacts(@Path("user_id") userId: Int): Response<ApiResponse<PaginationResponse<List<GetMyContactsResponse>>>>

    @POST(EndPoint.UPDATE_USER_DETAILS)
    suspend fun updateUserDetails(
        @Path("user_id") userId: Int,
        @Body body: UpdateMyDetailsRequest
    ): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_USER_DEVICES_COUNT)
    suspend fun getUserDevicesCount(@Path("user_id") userId: Int): Response<ApiResponse<UserDevicesCountResponse>>

    @PUT(EndPoint.UPDATE_USER_DEVICES_COUNT)
    suspend fun updateUserDevicesCount(
        @Path("user_id") userId: Int,
        @Body body: UpdateUserDevicesCountRequest
        ): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val UPDATE_USER_DETAILS = "users/update_my_account/{user_id}"
        const val GET_USER_DETAILS = "users/{user_id}"
        const val GET_BILL_TYPES = "users/get_bill_types"
        const val GET_MY_CONTACTS = "users/get_user_contacts_for_my_account/{user_id}?activ_yn=Y"
        const val GET_USER_DEVICES_COUNT = "users/get_user_devices_count/{user_id}"
        const val UPDATE_USER_DEVICES_COUNT = "users/update_user_devices_count/{user_id}"
    }
}