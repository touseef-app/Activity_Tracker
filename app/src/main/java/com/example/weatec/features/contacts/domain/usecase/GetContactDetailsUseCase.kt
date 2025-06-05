package com.example.weatec.features.contacts.domain.usecase

import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.domain.repository.ContactsRepository

class GetContactDetailsUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(contactId: Int): Result<Contact> {
        return repository.getContactDetails(contactId)
    }
}