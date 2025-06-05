package com.example.weatec.core.domain.use_case

import com.example.weatec.core.data.Contact
import com.example.weatec.core.domain.repository.ContactRepository

class UpdateContactUseCase(private val repository: ContactRepository) {

    suspend operator fun invoke(contact: Contact): Result<String> {
        return repository.updateContact(contact)
    }
}