package com.example.weatec.features.dashboard.presentation.dashboard

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
): ViewModel() {

    init {
        Log.d("ViewModel", "DashboardViewModel init")

    }

    var userSearchQuery = mutableStateOf("")

    var incidentReportOption = mutableStateOf("")

    private val _incidentReportOptions = mutableStateOf<List<String>>(
        listOf("Option A","Option B", "Option C")
    )
    val incidentReportOptions: State<List<String>> = _incidentReportOptions

    private val _userComments = mutableStateOf<List<String>>(
       listOf(
           "asdd",
           "asddasd  d d",
           "asddadsd"
       )
    )
    val userComments: State<List<String>> = _userComments

    fun onSearchClick() {

    }

    fun onViewReportClick() {

    }

}
