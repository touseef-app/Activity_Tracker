package com.example.weatec.core.domain.repository


interface UserRepository {

    suspend fun logout(): Result<String>
}