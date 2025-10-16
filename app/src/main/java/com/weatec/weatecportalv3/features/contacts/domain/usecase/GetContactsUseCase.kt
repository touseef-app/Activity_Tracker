package com.weatec.weatecportalv3.features.contacts.domain.usecase

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.api.GetContactsRequest
import com.weatec.weatecportalv3.features.contacts.domain.repository.ContactsRepository

class GetContactsUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(params: GetContactsRequest): Result<PaginationResponse<List<Contact>>> {
        return repository.getContactsList(params)
    }
}