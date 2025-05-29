package com.example.weatec.features.users.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.users.data.api.AddUserRequest
import com.example.weatec.features.users.domain.repository.UsersRepository

class AddUserUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(request: AddUserRequest): Result<NoData> {
        return usersRepository.addUser(request)
    }
}