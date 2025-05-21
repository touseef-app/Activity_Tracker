package com.example.weatec.features.users.presentation.assign_contact_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.incidents.data.UserType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AssignContactScreenViewModel @Inject constructor(
) : ViewModel() {

    private val _users = mutableStateOf<List<User>>(
        listOf(
            User("Jonathan 1", UserType.ADMIN),
            User("Jonathan 2", UserType.WMRC),
            User("Jonathan 3", UserType.USER),
            User("Jonathan 4", UserType.APP_REVIEWER),
            User("Jonathan 5", UserType.INITIAL_REVIEW),
        )
    )
    val users: State<List<User>> = _users

}