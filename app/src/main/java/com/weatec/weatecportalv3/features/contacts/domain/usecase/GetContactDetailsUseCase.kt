package com.weatec.weatecportalv3.features.contacts.domain.usecase

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository

class GetContactDetailsUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(contactId: Int): Result<Contact> {
        return repository.getContactDetails(contactId)
    }
}