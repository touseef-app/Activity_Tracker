package com.example.weatec.features.users.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.users.data.api.Contact
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetContactsUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(page: Int, perPage: Int, order : String, select : String): Result<PaginationResponse<List<Contact>>> {
        return usersRepository.getContacts(page, perPage, order, select)
    }
}