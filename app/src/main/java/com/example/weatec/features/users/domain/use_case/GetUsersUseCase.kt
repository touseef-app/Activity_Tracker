package com.example.weatec.features.users.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetUsersUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(params: GetUsersRequest): Result<PaginationResponse<List<User>>> {
        return usersRepository.getUsersList(params)
    }
}