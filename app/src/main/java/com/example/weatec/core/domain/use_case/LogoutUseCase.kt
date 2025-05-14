package com.example.weatec.core.domain.use_case

import com.example.weatec.core.domain.repository.UserRepository

class LogoutUseCase(private val userRepository: UserRepository) {

        suspend operator fun invoke(): Result<String> {
            return userRepository.logout()
        }
}