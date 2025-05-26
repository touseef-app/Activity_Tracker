package com.example.weatec.features.contacts.domain.usecase

import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.domain.repository.ContactsRepository
import com.example.weatec.features.users.domain.repository.UsersRepository

class AddNewContactUseCase(private val repository: ContactsRepository) {

    suspend operator fun invoke(contact: Contact): Result<Contact> {
        return repository.addNewContact(contact)
    }
}