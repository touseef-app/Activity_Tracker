package com.example.weatec.core.domain.use_case

import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow

class LogoutUseCase(private val userRepository: UserRepository) {

        suspend operator fun invoke(): Flow<ApiResource<ApiResponse<NoData>>> {
            return userRepository.logout()
        }
}