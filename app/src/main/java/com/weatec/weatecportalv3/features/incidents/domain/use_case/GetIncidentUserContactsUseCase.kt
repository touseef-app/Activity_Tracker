package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetIncidentUserContactsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(userId: Int, activeYN: String): Result<PaginationResponse<Map<ContactCategory, Contact>>> {
        return repository.getUserContacts(userId = userId, activeYN = activeYN)
    }
}