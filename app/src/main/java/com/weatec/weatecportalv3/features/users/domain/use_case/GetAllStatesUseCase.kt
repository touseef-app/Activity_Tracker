package com.weatec.weatecportalv3.features.users.domain.use_case

import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.features.users.domain.repository.UsersRepository

class GetAllStatesUseCase(private val usersRepository: UsersRepository) {

    suspend operator fun invoke(): Result<List<StateData>> {
        return usersRepository.getAllStates()
    }
}