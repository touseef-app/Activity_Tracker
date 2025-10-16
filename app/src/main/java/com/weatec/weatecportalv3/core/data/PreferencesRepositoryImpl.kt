package com.weatec.weatecportalv3.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.weatec.weatecportalv3.core.data.api.CurrentUser
import com.weatec.weatecportalv3.core.domain.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PreferencesRepositoryImpl @Inject constructor(
    private val preferenceDataStore: DataStore<Preferences>
) : PreferencesRepository {


    override suspend fun saveUser(currentUser: CurrentUser) {
        preferenceDataStore.edit {
            currentUser.userId?.let { userId -> it[PreferencesKeys.USER_ID] = userId.toString() }
            currentUser.name?.let { name -> it[PreferencesKeys.NAME] = name }
            currentUser.userName?.let { userName -> it[PreferencesKeys.USER_NAME] = userName }
            currentUser.email?.let { email -> it[PreferencesKeys.USER_EMAIL] = email }
            currentUser.role?.let { role -> it[PreferencesKeys.USER_ROLE] = role }
        }
    }


    override fun getUser(): Flow<CurrentUser> {
        return preferenceDataStore.data.map {
            CurrentUser(
                userId = it[PreferencesKeys.USER_ID]?.toIntOrNull(),
                name = it[PreferencesKeys.NAME],
                userName = it[PreferencesKeys.USER_NAME],
                email = it[PreferencesKeys.USER_EMAIL],
                role = it[PreferencesKeys.USER_ROLE],
            )
        }
    }

    override suspend fun saveUserToken(token: String) {
        preferenceDataStore.edit {
            it[PreferencesKeys.USER_TOKEN] = token
        }
    }

    override fun getUserToken(): Flow<String> {
        return preferenceDataStore.data.map { it[PreferencesKeys.USER_TOKEN] ?: "" }
    }

    override suspend fun deleteUser() {
        preferenceDataStore.edit {
            it.remove(PreferencesKeys.USER_ID)
            it.remove(PreferencesKeys.NAME)
            it.remove(PreferencesKeys.USER_NAME)
            it.remove(PreferencesKeys.USER_EMAIL)
            it.remove(PreferencesKeys.USER_ROLE)
        }
    }

    override suspend fun deleteUserToken() {
        preferenceDataStore.edit {
            it.remove(PreferencesKeys.USER_TOKEN)
        }
    }

    override suspend fun clearData() {
        deleteUser()
        deleteUserToken()
        preferenceDataStore.edit {
            it.remove(PreferencesKeys.FCM_TOKEN)
        }
    }

}

object PreferencesKeys {

    val USER_TOKEN = stringPreferencesKey("user_token")
    val USER_ID = stringPreferencesKey("user_id")
    val NAME = stringPreferencesKey("name")
    val USER_NAME = stringPreferencesKey("user_name")
    val USER_EMAIL = stringPreferencesKey("user_email")
    val USER_ROLE = stringPreferencesKey("user_role")

    //fcm
    val FCM_TOKEN = stringPreferencesKey("fcm_token")
}