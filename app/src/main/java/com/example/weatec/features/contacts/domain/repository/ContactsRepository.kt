package com.example.weatec.features.contacts.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.api.GetContactsRequest

interface ContactsRepository {

    suspend fun getContactsList(params: GetContactsRequest): Result<PaginationResponse<List<Contact>>>

    suspend fun addNewContact(contact : Contact): Result<Contact>

}