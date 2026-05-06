package com.weatec.weatecportalv3.features.system_rules.presentation.check_rules

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.system_rules.data.GetSiteRulesRequest
import com.weatec.weatecportalv3.features.system_rules.data.SiteRulesData
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetSiteRulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckRulesViewModel @Inject constructor(
    private val getSiteRulesUseCase: GetSiteRulesUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(false)
    var isFormSubmitted = mutableStateOf(false)
    val url = mutableStateOf("")
    val pageTitle = mutableStateOf("")

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _siteRulesData = mutableStateOf<SiteRulesData?>(null)
    val siteRulesData: State<SiteRulesData?> = _siteRulesData

    fun validateAndFetchData() {
        isFormSubmitted.value = true
        if (url.value.isNotEmpty() || pageTitle.value.isNotEmpty()) {
            getSiteRules()
        }
    }

    fun getSiteRules() {

        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)

            getSiteRulesUseCase.invoke(
                GetSiteRulesRequest(
                    pageTitle = pageTitle.value ?: "",
                    url = url.value ?: ""
                ))
                .onSuccess { result ->
                    _siteRulesData.value = result
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}