package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.features.users.data.api.EmailNewPasswordRequest
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class EmailNewPasswordUseCase(private val usersRepository: UsersRepository) {
    suspend operator fun invoke(request: EmailNewPasswordRequest): Result<String> {
        return usersRepository.emailNewPassword(request)
    }
}