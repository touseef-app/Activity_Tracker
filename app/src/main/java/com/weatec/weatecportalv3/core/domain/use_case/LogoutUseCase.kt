package com.weatec.weatecportalv3.core.domain.use_case

import com.weatec.weatecportalv3.core.domain.repository.UserRepository

class LogoutUseCase(private val userRepository: UserRepository) {

        suspend operator fun invoke(): Result<String> {
            return userRepository.logout()
        }
}