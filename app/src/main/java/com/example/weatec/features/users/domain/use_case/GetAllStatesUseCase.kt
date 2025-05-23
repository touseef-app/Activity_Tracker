package com.example.weatec.features.users.domain.use_case

import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.domain.repository.UsersRepository

class GetAllStatesUseCase(private val usersRepository: UsersRepository) {

    suspend operator fun invoke(): Result<List<StateData>> {
        return usersRepository.getAllStates()
    }
}