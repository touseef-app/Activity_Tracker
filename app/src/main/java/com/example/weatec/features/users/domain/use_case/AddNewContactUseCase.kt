package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.api.Contact
import com.example.weatec.features.users.domain.repository.UsersRepository

class AddNewContactUseCase(private val usersRepository: UsersRepository) {

    suspend operator fun invoke(contact: Contact): Result<Contact> {
        return usersRepository.addNewContact(contact)
    }
}