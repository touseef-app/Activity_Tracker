package com.weatec.weatecportalv3.features.contacts.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.ContactLinkUser
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query


interface ContactsService {
    @POST(EndPoint.GET_CONTACTS)
    suspend fun getContacts(
        @Body body: GetContactsRequest
    ): Response<ApiResponse<PaginationResponse<List<Contact>>>>

    @GET(EndPoint.GET_CONTACTS)
    suspend fun getAllContacts(
        @Query("order") order: String,
        @Query("pagination") pagination: Boolean,
    ): Response<ApiResponse<List<Contact>>>

    @POST(EndPoint.CONTACTS)
    suspend fun addNewContact(
        @Body body: Contact
    ): Response<ApiResponse<Contact>>

    @GET(EndPoint.GET_CONTACT_DETAILS)
    suspend fun getContactDetails(@Path("contact_id") contactId: Int): Response<ApiResponse<Contact>>

    @POST(EndPoint.UPDATE_CONTACT_DETAILS)
    suspend fun updateContactDetails(
        @Path("contact_id") contactId: Int,
        @Body body: Contact
    ): Response<ApiResponse<NoData>>

    @DELETE(EndPoint.DELETE_DEVICE)
    suspend fun deleteContact(@Path("contact_id") contactId: Int): Response<ApiResponse<NoData>>

    @GET(EndPoint.GET_CONTACT_LINKED_USERS)
    suspend fun getContactLinkedContacts(@Path("contact_id") contactId: Int): Response<ApiResponse<List<ContactLinkUser>>>

    private object EndPoint {
        const val GET_CONTACTS = "contacts/filter"
        const val CONTACTS = "contacts"
        const val GET_CONTACT_DETAILS = "contacts/{contact_id}"
        const val UPDATE_CONTACT_DETAILS = "contacts/{contact_id}"
        const val DELETE_DEVICE = "contacts/{contact_id}"
        const val GET_CONTACT_LINKED_USERS =
            "contacts/contact_users/{contact_id}?&activ_yn=Y&select=user_name_tx as name_tx"
    }
}