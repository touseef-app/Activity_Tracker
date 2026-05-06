package com.weatec.weatecportalv3.features.email_templates.presentation.email_history

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistory
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistoryFilters
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistoryStats
import com.weatec.weatecportalv3.features.email_templates.data.api.GetEmailHistoryRequest
import com.weatec.weatecportalv3.features.email_templates.domain.use_case.GetEmailHistoryStatsUseCase
import com.weatec.weatecportalv3.features.email_templates.domain.use_case.GetEmailHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmailHistoryListViewModel @Inject constructor(
    private val getEmailHistoryUseCase: GetEmailHistoryUseCase,
    private val getEmailHistoryStatsUseCase: GetEmailHistoryStatsUseCase,
) : ViewModel() {

    val selectedTemplate = mutableStateOf<EmailHistory?>(null)
    val showLoader = mutableStateOf(true)
    val statsLoader = mutableStateOf(true)

    var currentPage: Int = 1
    var totalPages: Int = 1

    private val _selectedFilters = mutableStateOf<EmailHistoryFilters?>(null)
    val selectedFilters = _selectedFilters

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _emailList = mutableStateOf<List<EmailHistory>>(emptyList())
    val emailList: State<List<EmailHistory>> = _emailList

    private var _emailHistoryStats = mutableStateOf<EmailHistoryStats?>(null)
    val emailHistoryStats: State<EmailHistoryStats?> = _emailHistoryStats

    init {
        viewModelScope.launch {
            resetList()
            getEmailHistoryStats()
        }
    }

    fun updateFilters(newFilters: EmailHistoryFilters) {
        _selectedFilters.value = newFilters
        resetList()
    }

    fun presetFilters() {
        val filters = EmailHistoryFilters()
        updateFilters(filters)
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getTemplates(page = currentPage + 1)
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        _emailList.value = emptyList()
        getTemplates(currentPage)
    }

    private fun getTemplates(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getEmailHistoryUseCase.invoke(
                GetEmailHistoryRequest(
                    batch = selectedFilters.value?.batch?.toIntOrNull(),
                    createdAt = if (_selectedFilters.value?.startDate != null) "like:" + _selectedFilters.value?.startDate else null,
                    order = "desc",
                    recipient = if (_selectedFilters.value?.recipient != null) "like:"+selectedFilters.value?.recipient else null,
                    sort = "created_at",
                    status = if (_selectedFilters.value?.status != null) "like:"+selectedFilters.value?.status else null,
                    subject = if (_selectedFilters.value?.subject != null) "like:"+selectedFilters.value?.subject else null,
                    currentPage = page,
                )
            ).onSuccess { result ->
                currentPage = result.currentPage
                totalPages = result.totalPages
                _emailList.value += result.data ?: emptyList()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    private fun getEmailHistoryStats() {
        viewModelScope.launch {
            statsLoader.value = true
            getEmailHistoryStatsUseCase.invoke().onSuccess { result ->
                _emailHistoryStats.value = result
                statsLoader.value = false
            }.onFailure { error ->
                statsLoader.value = false
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}