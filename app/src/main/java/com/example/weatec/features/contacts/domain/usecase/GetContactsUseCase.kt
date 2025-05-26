package com.example.weatec.features.contacts.domain.usecase

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.api.GetContactsRequest
import com.example.weatec.features.contacts.domain.repository.ContactsRepository

class GetContactsUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(params: GetContactsRequest): Result<PaginationResponse<List<Contact>>> {
        return repository.getContactsList(params)
    }
}