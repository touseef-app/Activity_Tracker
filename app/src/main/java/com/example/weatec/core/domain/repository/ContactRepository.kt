package com.example.weatec.core.domain.repository

import com.example.weatec.core.data.Contact


interface ContactRepository {

    suspend fun updateContact(contact: Contact): Result<String>
}