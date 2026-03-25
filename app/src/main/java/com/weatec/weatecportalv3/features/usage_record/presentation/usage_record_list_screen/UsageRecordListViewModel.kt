package com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_list_screen

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters
import com.weatec.weatecportalv3.features.usage_record.data.api.GetEventsRequest
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetFilteredEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsageRecordListViewModel @Inject constructor(
    private val getFilteredEventsUseCase: GetFilteredEventsUseCase,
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

    private var _records = mutableStateOf<List<Event>>(emptyList())
    val records: MutableState<List<Event>> = _records

    var currentPage: Int = 1
//    var totalPages: Int = 1
    var hasNext: Boolean = false

    fun loadNextPage() {
        if (hasNext/*currentPage < totalPages*/ && !showLoader.value) {
            getRecords(currentPage + 1)
        }
    }

    fun presetFilters(sources: List<DropdownItem>) {
        updateFilters(UsageRecordListFilters(source = sources.first()))
    }

    private fun resetList() {
        currentPage = 1
//        totalPages = 1
        hasNext = false
        getRecords(currentPage)
    }

    fun getRecords(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            var score = if(_selectedFilters.value?.scoreFrom != null) ">=::${_selectedFilters.value?.scoreFrom}" else null
            if (_selectedFilters.value?.scoreTo != null) {
                score = "<=::${_selectedFilters.value?.scoreTo}||" + score
            }
            getFilteredEventsUseCase.invoke(
                GetEventsRequest(
                    rules = "<>::0||<>::3",
                    type = _selectedFilters.value?.type?.value,
                    source = _selectedFilters.value?.source?.value,
                    pageTitle = if (_selectedFilters.value?.pageTitle != null) "like:" + _selectedFilters.value?.pageTitle else null,
                    url = if (_selectedFilters.value?.url != null) "like:" + _selectedFilters.value?.url else null,
                    userId = if (_selectedFilters.value?.user?.userId == -1) "IS_NULL" else _selectedFilters.value?.user?.userId.toString(),
                    deviceId = _selectedFilters.value?.device?.deviceId.toString(),
                    appName = if (_selectedFilters.value?.appName != null) "like:" + _selectedFilters.value?.appName else null,
                    date = "<=::${_selectedFilters.value?.endDate}||>=::${_selectedFilters.value?.startDate}",
                    score = score,
                    responseType = "datacount",
                    select = "device_internal_id,event_id,url_tx,title_tx,app_title_tx,extra,type_cd,score_nr,users.name_tx as user_name_tx,events.creat_dt",
                    currentPage = page
                )
            ).onSuccess { result ->
                _records.value = _records.value + (result.data ?: emptyList())
                currentPage = result.currentPage
//                totalPages = result.totalPages
                hasNext = result.nextPageUrl != null
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}