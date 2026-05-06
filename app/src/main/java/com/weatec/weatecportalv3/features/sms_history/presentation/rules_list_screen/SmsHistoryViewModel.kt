package com.weatec.weatecportalv3.features.sms_history.presentation.rules_list_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistory
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistoryFilters
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistoryRequest
import com.weatec.weatecportalv3.features.sms_history.domain.usecase.GetSmsHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class SmsHistoryViewModel @Inject constructor(
    private val getSmsHistoryUseCase: GetSmsHistoryUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _listData = mutableStateOf<List<SmsHistory>>(emptyList())
    val listData: State<List<SmsHistory>> = _listData

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _selectedFilters = mutableStateOf(SmsHistoryFilters())
    val selectedFilters = _selectedFilters

    init {
        getList(currentPage)
    }

    fun updateFilters(newFilters: SmsHistoryFilters) {
        _selectedFilters.value = newFilters
        _listData.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        val filters = SmsHistoryFilters()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getList(currentPage + 1)
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getList(currentPage)
    }

    fun getList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            var date = ""
            if(_selectedFilters.value.date?.isNotEmpty() == true) {
                date = ">=::${_selectedFilters.value.date}||<=::${_selectedFilters.value.date}"
            }
            getSmsHistoryUseCase.invoke(
                SmsHistoryRequest(
                    message = _selectedFilters.value.message,
                    recipient = _selectedFilters.value.recipient,
                    status = _selectedFilters.value.status,
                    order = "desc",
                    sort = "creat_dt",
                    createdDate = date,
                    page = page,
                )
            ).onSuccess { result ->
                _listData.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}