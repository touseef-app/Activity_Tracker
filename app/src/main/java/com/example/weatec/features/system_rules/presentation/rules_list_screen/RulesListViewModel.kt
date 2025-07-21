package com.example.weatec.features.system_rules.presentation.rules_list_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.utils.formatPhoneNumber
import com.example.weatec.features.contacts.data.ContactsListFilters
import com.example.weatec.features.contacts.data.api.GetContactsRequest
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.domain.usecase.GetCategoryLevelsUseCase
import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.features.system_rules.data.RulesListFilters
import com.example.weatec.features.system_rules.data.api.GetRulesRequest
import com.example.weatec.features.system_rules.domain.usecase.GetRulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class RulesListViewModel @Inject constructor(
    private val getRulesUseCase: GetRulesUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _listData = mutableStateOf<List<Rule>>(emptyList())
    val listData: State<List<Rule>> = _listData

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _selectedFilters = mutableStateOf(RulesListFilters())
    val selectedFilters = _selectedFilters

    init {
        getList(currentPage)
    }

    fun updateFilters(newFilters: RulesListFilters) {
        _selectedFilters.value = newFilters
        _listData.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = RulesListFilters()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages) {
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
            var points = ""
            if(_selectedFilters.value.pointsTo?.isNotEmpty() == true) {
                points = "<=::${_selectedFilters.value.pointsTo}"
            }
            if(_selectedFilters.value.pointsFrom?.isNotEmpty() == true) {
                if (points.isNotEmpty()) {
                    points += "||"
                }
                points += ">=::${_selectedFilters.value.pointsFrom}"
            }
            getRulesUseCase.invoke(
                GetRulesRequest(
                    adjustTypeCD = _selectedFilters.value.pointsType,
                    ruleType = _selectedFilters.value.ruleType?.ruleTypeCd,
                    groupId = _selectedFilters.value.group?.groupId,
                    finalYN = _selectedFilters.value.finalYN,
                    keywordURL = _selectedFilters.value.keywordURL?.let { "like:$it" },
                    userId = _selectedFilters.value.user?.userId,
                    device = _selectedFilters.value.device?.deviceId,
                    endDate = _selectedFilters.value.endDate,
                    startDate = _selectedFilters.value.startDate,
                    points = if (points.isEmpty()) null else points,
                    showExpiredTempRules = if (_selectedFilters.value.showExpiredTempRules == true) "Y" else null,
                    showInactiveRules = if (_selectedFilters.value.showInactiveRules == true) "Y" else null,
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