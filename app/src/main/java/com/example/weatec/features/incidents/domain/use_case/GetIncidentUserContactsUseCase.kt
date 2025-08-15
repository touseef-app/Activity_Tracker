package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.domain.ContactCategory
import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetIncidentUserContactsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(userId: Int, activeYN: String): Result<PaginationResponse<Map<ContactCategory, Contact>>> {
        return repository.getUserContacts(userId = userId, activeYN = activeYN)
    }
}