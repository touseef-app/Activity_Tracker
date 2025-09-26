package com.example.weatec.features.email_templates.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.device_high_scoring.data.DeviceHighScoring
import com.example.weatec.features.device_high_scoring.data.api.GetDevicesHighScoringRequest
import com.example.weatec.features.device_high_scoring.domain.use_case.GetDevicesHighScoringUseCase
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.email_templates.data.api.GetEmailTemplatesRequest
import com.example.weatec.features.email_templates.domain.use_case.DeleteEmailTemplateUseCase
import com.example.weatec.features.email_templates.domain.use_case.GetEmailTemplatesUseCase
import com.example.weatec.features.installer_source.domain.use_case.UpdateInstallerSourceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class EmailTemplatesListViewModel @Inject constructor(
    private val getEmailTemplatesUseCase: GetEmailTemplatesUseCase,
    private val deleteEmailTemplateUseCase: DeleteEmailTemplateUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(false)
    val selectedTemplate = mutableStateOf<EmailTemplate?>(null)

    var currentPage: Int = 1
    var totalPages: Int = 1


    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _emailTemplatesList = mutableStateOf<List<EmailTemplate>>(emptyList())
    val emailTemplatesList: State<List<EmailTemplate>> = _emailTemplatesList

    init {
        resetList()
    }

    fun deleteTemplate() {
        if (selectedTemplate.value != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                deleteEmailTemplateUseCase.invoke(selectedTemplate.value!!.id ?: 0).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.RecordDeleted("Email Template deleted successfully"))
                    selectedTemplate.value = null
                    resetList()
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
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
        _emailTemplatesList.value = emptyList()
        getTemplates(currentPage)
    }

    private fun getTemplates(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getEmailTemplatesUseCase.invoke(
                GetEmailTemplatesRequest(
                    currentPage = page,
                )
            ).onSuccess { result ->
                currentPage = result.currentPage
                totalPages = result.totalPages
                _emailTemplatesList.value += result.data ?: emptyList()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}