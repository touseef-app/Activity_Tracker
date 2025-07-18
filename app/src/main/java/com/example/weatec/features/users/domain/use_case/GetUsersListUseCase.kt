package com.example.weatec.features.users.domain.use_case

import com.example.weatec.core.data.api.User
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetUsersListUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(request: GetUsersRequest): Result<List<User>>  {
        return usersRepository.getUserList(request)
    }
}