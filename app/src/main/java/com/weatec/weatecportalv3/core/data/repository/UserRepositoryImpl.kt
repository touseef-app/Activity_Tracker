package com.weatec.weatecportalv3.core.data.repository

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.UserService
import com.weatec.weatecportalv3.core.domain.PreferencesRepository
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.core.domain.repository.UserRepository

class UserRepositoryImpl(
    private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val userService: UserService
) : UserRepository, BaseRepository(context = context) {

    override suspend fun logout(): Result<String> {

        val result = getResult(
            apiCall = { userService.logout() },
            mapper = { it.message }
        )

        preferencesRepository.clearData()

        return result

//        return getResult(
//            apiCall = { userService.logout() },
//            mapper = { it.message } )

    }

}