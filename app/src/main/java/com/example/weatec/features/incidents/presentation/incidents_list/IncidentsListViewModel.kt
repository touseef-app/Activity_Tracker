package com.example.weatec.features.incidents.presentation.incidents_list

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.data.IncidentListFilters
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.users.data.UsersListFilters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class IncidentsListViewModel @Inject constructor(
) : ViewModel() {

    private val _selectedFilters = mutableStateOf(IncidentListFilters())
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: IncidentListFilters) {
        _selectedFilters.value = newFilters
    }

    private val _incidents = mutableStateOf(
        listOf(
            Incident(),
            Incident(image = "https://picsum.photos/seed/picsum/300/200"),
//            Incident(),
//            Incident(),
//            Incident(),
//            Incident(),
//            Incident(),
//            Incident(),
//            Incident(),
//            Incident(),
        )
    )
    val incidents: State<List<Incident>> = _incidents

}