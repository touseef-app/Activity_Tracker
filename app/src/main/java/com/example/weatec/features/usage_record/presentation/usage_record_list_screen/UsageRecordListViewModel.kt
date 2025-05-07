package com.example.weatec.features.usage_record.presentation.usage_record_list_screen

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class UsageRecordListViewModel @Inject constructor(
) : ViewModel() {

    init {
        Log.d("ViewModel", "UsageRecordListViewModel init")
    }

    private val _selectedFilters = mutableStateOf(UsageRecordListFilters())
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: UsageRecordListFilters) {
        _selectedFilters.value = newFilters
    }

//    private val _users = mutableStateOf<List<User>>(
//        listOf(
//            User("Jonathan", UserType.ADMIN),
//            User("Jonathan", UserType.WMRC),
//            User("Jonathan", UserType.USER),
//            User("Jonathan", UserType.APP_REVIEW),
//            User("Jonathan", UserType.INITIAL_REVIEW),
//        )
//    )
//    val users: State<List<User>> = _users

}