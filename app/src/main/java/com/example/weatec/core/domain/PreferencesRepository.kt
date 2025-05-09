package com.example.weatec.core.domain

import com.example.weatec.core.data.api.User
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {

    suspend fun saveUser(user: User)

    fun getUser(): Flow<User>

    suspend fun saveUserToken(token: String)

    fun getUserToken(): Flow<String?>

    suspend fun deleteUser()

    suspend fun deleteUserToken()

    suspend fun clearData()

}