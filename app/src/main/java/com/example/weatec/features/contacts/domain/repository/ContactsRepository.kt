package com.example.weatec.features.contacts.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.ContactLinkUser
import com.example.weatec.features.contacts.data.api.GetContactsRequest

interface ContactsRepository {

    suspend fun getContactsList(params: GetContactsRequest): Result<PaginationResponse<List<Contact>>>

    suspend fun getAllContacts(order: String, pagination: Boolean): Result<List<Contact>>

    suspend fun addNewContact(contact: Contact): Result<Contact>

    suspend fun getContactDetails(contactId: Int): Result<Contact>

    suspend fun updateContactDetails(contact: Contact): Result<NoData>

    suspend fun deleteContact(contactId: Int): Result<NoData>

    suspend fun getContactLinkedUsers(contactId: Int): Result<List<ContactLinkUser>>
}