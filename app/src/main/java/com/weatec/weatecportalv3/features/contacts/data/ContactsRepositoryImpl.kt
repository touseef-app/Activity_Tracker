package com.weatec.weatecportalv3.features.contacts.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.contacts.data.api.ContactsService
import com.weatec.weatecportalv3.features.contacts.data.api.GetContactsRequest
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository


class ContactsRepositoryImpl(
    private val context: Context,
    private val service: ContactsService
) : ContactsRepository, BaseRepository(context = context) {

    override suspend fun getContactsList(params: GetContactsRequest): Result<PaginationResponse<List<Contact>>> {
        return getResult(
            apiCall =  { service.getContacts(params) },
            mapper = {
                it.data
            })
    }

    override suspend fun getAllContacts(
        order: String,
        pagination: Boolean
    ): Result<List<Contact>> {
        return getResult(
            apiCall = { service.getAllContacts(order = order, pagination = pagination) },
            mapper = { it.data }
        )
    }

    override suspend fun addNewContact(contact: Contact): Result<Contact> {
        return getResult(
            apiCall = { service.addNewContact(contact) },
            mapper = { it.data }
        )
    }

    override suspend fun getContactDetails(contactId : Int): Result<Contact> {
        return getResult(
            apiCall = { service.getContactDetails(contactId) },
            mapper = { it.data }
        )
    }

    override suspend fun updateContactDetails(contact : Contact): Result<NoData> {
        return getResult(
            apiCall = { service.updateContactDetails(contact.contactId, contact) },
            mapper = { it.data }
        )
    }

    override suspend fun deleteContact(contactId : Int): Result<NoData> {
        return getResult(
            apiCall = { service.deleteContact(contactId) },
            mapper = { it.data }
        )
    }

    override suspend fun getContactLinkedUsers(contactId: Int): Result<List<ContactLinkUser>> {
        return getResult(
            apiCall = { service.getContactLinkedContacts(contactId) },
            mapper = { it.data }
        )
    }

}