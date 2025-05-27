package com.example.weatec.features.contacts.domain.usecase

import com.example.weatec.core.data.api.User
import com.example.weatec.features.contacts.data.ContactLinkUser
import com.example.weatec.features.contacts.domain.repository.ContactsRepository


class GetContactLinkedUsersUseCase(private val repository: ContactsRepository) {
    suspend operator fun invoke(contactId: Int): Result<List<ContactLinkUser>> {
        return repository.getContactLinkedUsers(contactId)
    }
}