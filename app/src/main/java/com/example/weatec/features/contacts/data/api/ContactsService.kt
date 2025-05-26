package com.example.weatec.features.contacts.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.api.GetContactsRequest
import com.example.weatec.features.users.data.api.UsersService
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST


interface ContactsService {
    @POST(EndPoint.GET_CONTACTS)
    suspend fun getContacts(
        @Body body: GetContactsRequest
    ): Response<ApiResponse<PaginationResponse<List<Contact>>>>

    @POST(EndPoint.CONTACTS)
    suspend fun addNewContact(
        @Body body: Contact
    ): Response<ApiResponse<Contact>>

    private object EndPoint {
        const val GET_CONTACTS = "contacts/filter"
        const val CONTACTS = "contacts"
    }
}