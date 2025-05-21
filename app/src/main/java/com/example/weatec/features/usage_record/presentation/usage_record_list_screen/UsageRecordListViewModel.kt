package com.example.weatec.features.usage_record.presentation.usage_record_list_screen

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.features.usage_record.data.api.GetRecordsRequest
import com.example.weatec.features.usage_record.domain.use_case.GetRecordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsageRecordListViewModel @Inject constructor(
    private val getRecordsUseCase: GetRecordsUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _selectedFilters = mutableStateOf<UsageRecordListFilters?>(null)
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: UsageRecordListFilters) {
        _selectedFilters.value = newFilters
        _records.value = emptyList()
        resetList()
    }

    private var _records = mutableStateOf<List<UsageRecord>>(emptyList())
    val records: MutableState<List<UsageRecord>> = _records

    var currentPage: Int = 1
    var totalPages: Int = 1

    fun loadNextPage() {
        if (currentPage + 1 < totalPages) {
            currentPage += 1
            getRecords()
        }
    }

    fun presetFilters(sources: List<DropdownItem>) {
        updateFilters(UsageRecordListFilters(source = sources.first()))
        resetList()
    }

    private fun resetList() {
        currentPage = 1
        totalPages = 1
        getRecords()
    }

    fun getRecords() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getRecordsUseCase.invoke(
                GetRecordsRequest(
                    rules = "<>::0||<>::3",
                    type = _selectedFilters.value?.type?.value,
                    source = _selectedFilters.value?.source?.value,
                    pageTitle = if (_selectedFilters.value?.pageTitle != null) "like:" + _selectedFilters.value?.pageTitle else null,
                    url = if (_selectedFilters.value?.url != null) "like:" + _selectedFilters.value?.url else null,
                    userId = if (_selectedFilters.value?.user?.userId == -1) "IS_NULL" else _selectedFilters.value?.user?.userId.toString(),
                    deviceId = _selectedFilters.value?.device?.deviceId.toString(),
                    appName = if (_selectedFilters.value?.appName != null) "like:" + _selectedFilters.value?.appName else null,
                    date = "<=::${_selectedFilters.value?.endDate}||>=::${_selectedFilters.value?.startDate}",
                    currentPage = currentPage
                )
            ).onSuccess { result ->
                _records.value = _records.value + (result.data ?: emptyList())
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}