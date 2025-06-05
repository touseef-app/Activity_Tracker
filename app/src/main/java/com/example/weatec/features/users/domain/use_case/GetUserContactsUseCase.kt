package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.ContactCategory
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetUserContactsUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int, activeYN: String): Result<PaginationResponse<Map<ContactCategory, Contact>>> {
        return usersRepository.getUserContacts(userId = userId, activeYN = activeYN)
    }
}