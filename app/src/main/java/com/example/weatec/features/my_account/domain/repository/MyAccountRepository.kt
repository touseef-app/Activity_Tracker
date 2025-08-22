package com.example.weatec.features.my_account.domain.repository

import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.User
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.core.data.DropdownItem
import com.example.weatec.features.my_account.data.api.UpdateMyDetailsRequest

interface MyAccountRepository {

    suspend fun getUserDetails(userId: Int): Result<User>

    suspend fun updateUserDetails(params: UpdateMyDetailsRequest): Result<NoData>

    suspend fun getBillTypes(): Result<List<DropdownItem>>

    suspend fun getMyContacts(userId: Int): Result<List<Contact>>

    suspend fun getUserDevicesCount(userId: Int): Result<Int>

    suspend fun updateUserDevicesCount(userId: Int, count: Int): Result<String>

}