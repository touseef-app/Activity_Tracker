package com.example.weatec.features.dashboard.presentation.openIncidents

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import javax.inject.Inject

class OpenIncidentsViewModel @Inject constructor(
): ViewModel() {

    private val _users = mutableStateOf<List<String>>(
        listOf(
            "asdd",
            "asddasd  d d",
            "asddadsd"
        )
    )
    val users: State<List<String>> = _users
}