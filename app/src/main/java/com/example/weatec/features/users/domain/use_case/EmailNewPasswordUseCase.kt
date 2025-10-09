package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.api.EmailNewPasswordRequest
import com.example.weatec.features.users.domain.repository.UsersRepository

class EmailNewPasswordUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(request: EmailNewPasswordRequest): Result<String> {
        return usersRepository.emailNewPassword(request)
    }
}