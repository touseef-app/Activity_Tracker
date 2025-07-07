package com.example.weatec.features.my_account.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.features.devices.data.DropdownItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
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

    private object EndPoint {
        const val UPDATE_USER_DETAILS = "users/update_my_account/{user_id}"
        const val GET_USER_DETAILS = "users/{user_id}"
        const val GET_BILL_TYPES = "users/get_bill_types"
        const val GET_MY_CONTACTS = "users/get_user_contacts_for_my_account/{user_id}?activ_yn=Y"
    }
}