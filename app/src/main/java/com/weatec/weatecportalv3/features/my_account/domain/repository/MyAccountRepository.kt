package com.weatec.weatecportalv3.features.my_account.domain.repository

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.my_account.data.api.UpdateMyDetailsRequest
import com.weatec.weatecportalv3.features.my_account.data.api.UserDevicesCountResponse

interface MyAccountRepository {

    suspend fun getUserDetails(userId: Int): Result<User>

    suspend fun updateUserDetails(params: UpdateMyDetailsRequest): Result<NoData>

    suspend fun getBillTypes(): Result<List<DropdownItem>>

    suspend fun getMyContacts(userId: Int): Result<List<Contact>>

    suspend fun getUserDevicesCount(userId: Int): Result<UserDevicesCountResponse>

    suspend fun updateUserDevicesCount(userId: Int, count: Int): Result<String>

}