package com.example.weatec.features.contacts.data

import android.content.Context
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.contacts.data.api.ContactsService
import com.example.weatec.features.contacts.data.api.GetContactsRequest
import com.example.weatec.features.contacts.domain.repository.ContactsRepository
import com.example.weatec.features.users.data.api.UsersService
import com.example.weatec.features.users.domain.repository.UsersRepository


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

    override suspend fun addNewContact(contact: Contact): Result<Contact> {
        return getResult(
            apiCall = { service.addNewContact(contact) },
            mapper = { it.data }
        )
    }

}