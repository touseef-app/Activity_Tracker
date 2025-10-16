package com.weatec.weatecportalv3.features.contacts.domain.usecase

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository

class AddNewContactUseCase(private val repository: ContactsRepository) {

    suspend operator fun invoke(contact: Contact): Result<Contact> {
        return repository.addNewContact(contact)
    }
}