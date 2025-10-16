package com.weatec.weatecportalv3.core.domain.repository


interface UserRepository {

    suspend fun logout(): Result<String>
}