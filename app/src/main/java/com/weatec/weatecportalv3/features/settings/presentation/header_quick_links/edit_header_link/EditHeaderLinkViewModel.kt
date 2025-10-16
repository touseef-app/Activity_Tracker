package com.weatec.weatecportalv3.features.settings.presentation.header_quick_links.edit_header_link

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.settings.data.HeaderLink
import com.weatec.weatecportalv3.features.settings.domain.usecase.CreateHeaderLinkUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.DeleteHeaderLinkUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetHeaderLinkUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateHeaderLinkUseCase
import com.weatec.weatecportalv3.features.settings.navigation.EditHeaderLinkDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditHeaderLinkViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getHeaderLinkUseCase: GetHeaderLinkUseCase,
    private val updateHeaderLinkUseCase: UpdateHeaderLinkUseCase,
    private val createHeaderLinkUseCase: CreateHeaderLinkUseCase,
    private val deleteHeaderLinkUseCase: DeleteHeaderLinkUseCase
) : ViewModel() {
    val id = savedStateHandle.toRoute<EditHeaderLinkDetails>().id
    val showDeleteDialog = mutableStateOf(false)

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var name = mutableStateOf<String?>(null)
    var enableYN = mutableStateOf<String?>(null)
    var url = mutableStateOf<String?>(null)

    private var _headerLink = mutableStateOf<HeaderLink?>(null)
    val headerLink = _headerLink

    init {
        if (id != null) {
            getDetails(id)
        }
    }

    private fun populate() {
        val headerLink = _headerLink.value
        if (headerLink != null) {
            name.value = headerLink.linkTx ?: ""
            enableYN.value = headerLink.enableYN ?: ""
            url.value = headerLink.linkUrl ?: ""
        }
    }

    private fun getDetails(type: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getHeaderLinkUseCase.invoke(type).onSuccess {
                _headerLink.value = it
                populate()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave() {
        if (
            (name.value == null || name.value?.isEmpty() == true) ||
            (url.value == null || url.value?.isEmpty() == true) ||
            (enableYN.value == null || enableYN.value?.isEmpty() == true)
        ) {
            return
        }
        val headerLink = _headerLink.value

        if (headerLink?.linkId != null) {
            updateRule(
                headerLink.copy(
                    linkTx = name.value,
                    enableYN = enableYN.value,
                    linkUrl = url.value,
                )
            )
        } else {
            createHeaderLink(
                HeaderLink(
                    linkTx = name.value,
                    enableYN = enableYN.value,
                    activeYN = "Y",
                    linkUrl = url.value,
                    _method = null
                )
            )
        }
    }

    private fun createHeaderLink(headerLink: HeaderLink) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            createHeaderLinkUseCase.invoke(headerLink).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Header Link created successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    private fun updateRule(headerLink: HeaderLink) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateHeaderLinkUseCase.invoke(
                headerLink.copy(
                    linkTx = name.value,
                    enableYN = enableYN.value,
                    linkUrl = url.value,
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Header link updated successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onDelete() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteHeaderLinkUseCase.invoke(id ?: -1)
                .onSuccess {
                    _uiEvent.emit(DefaultUiEvent.RecordDeleted(it))
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
        }
    }


}