package com.example.weatec.features.contacts.presentation.assign_contact_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.contacts.data.Contact
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AssignContactScreenViewModel @Inject constructor(
) : ViewModel() {

    private val _users = mutableStateOf<List<Contact>>(
        listOf(
            Contact(
                name = "Jonathan",
                companyName = "ABC"
            ),
        )
    )
    val users: State<List<Contact>> = _users

}