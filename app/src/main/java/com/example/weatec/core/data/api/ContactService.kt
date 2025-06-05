package com.example.weatec.core.data.api

import com.example.weatec.core.data.Contact
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface ContactService {

    @POST(EndPoint.UPDATE_CONTACT)
    suspend fun updateContact(
        @Path("contact_id") contactId: Int,
        @Body contact: Contact
    ): Response<ApiResponse<NoData>>

    private object EndPoint {
        const val UPDATE_CONTACT = "contacts/{contact_id}"
    }
}