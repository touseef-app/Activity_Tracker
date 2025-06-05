package com.example.weatec.core.data.repository

import android.content.Context
import com.example.weatec.core.data.Contact
import com.example.weatec.core.data.api.ContactService
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.core.domain.repository.ContactRepository

class ContactRepositoryImpl(
    private val context: Context,
    private val service: ContactService
) : ContactRepository, BaseRepository(context = context) {

    override suspend fun updateContact(contact: Contact): Result<String> {
        return getResult(
            apiCall = { service.updateContact(contactId = contact.contactId, contact = contact)},
            mapper = { it.message }
        )
    }

}