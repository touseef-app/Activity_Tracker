package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.data.api.UpdateUserRequest
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class UpdateUserUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(userId: Int, body: UpdateUserRequest): Result<String> {
        return usersRepository.updateUser( userId = userId, body = body )
    }
}