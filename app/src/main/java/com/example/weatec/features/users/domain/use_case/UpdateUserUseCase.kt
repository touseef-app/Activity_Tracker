package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.api.UpdateUserRequest
import com.example.weatec.features.users.domain.repository.UsersRepository

class UpdateUserUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int, body: UpdateUserRequest): Result<String> {
        return usersRepository.updateUser( userId = userId, body = body )
    }
}