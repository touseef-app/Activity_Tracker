package com.weatec.weatecportalv3.features.my_account.domain.use_case

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.my_account.domain.repository.MyAccountRepository

class GetMyContactsUseCase(private val repository: MyAccountRepository) {
    suspend operator fun invoke(userId: Int): Result<List<Contact>> {
        return repository.getMyContacts(userId)
    }
}