package com.weatec.weatecportalv3.features.email_templates.presentation.email_history

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistory
import com.weatec.weatecportalv3.features.email_templates.data.api.GetEmailTemplatesRequest
import com.weatec.weatecportalv3.features.email_templates.domain.use_case.GetEmailHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class EmailHistoryListViewModel @Inject constructor(
    private val getEmailHistoryUseCase: GetEmailHistoryUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(true)

    var currentPage: Int = 1
    var totalPages: Int = 1


    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _emailList = mutableStateOf<List<EmailHistory>>(emptyList())
    val emailList: State<List<EmailHistory>> = _emailList

    init {
        viewModelScope.launch {
            resetList()
        }
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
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
                GetEmailTemplatesRequest(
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

}