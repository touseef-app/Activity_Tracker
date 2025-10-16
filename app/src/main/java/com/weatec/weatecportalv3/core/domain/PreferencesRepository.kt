package com.weatec.weatecportalv3.core.domain

import com.weatec.weatecportalv3.core.data.api.CurrentUser
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {

    suspend fun saveUser(currentUser: CurrentUser)

    fun getUser(): Flow<CurrentUser>

    suspend fun saveUserToken(token: String)

    fun getUserToken(): Flow<String?>

    suspend fun deleteUser()

    suspend fun deleteUserToken()

    suspend fun clearData()

}