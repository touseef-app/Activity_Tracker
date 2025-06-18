package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.example.weatec.features.users.data.RuleData
import com.example.weatec.features.users.domain.use_case.GetUserRulesUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class RulesSpecificToUserViewModel @Inject constructor(
    private val getUserRulesUseCase: GetUserRulesUseCase,
    private val userId: Int,
) : ViewModel() {

    private var _userRulesState = MutableStateFlow(UserRulesState())
    val userRulesState = _userRulesState.asStateFlow()

    var showLoader =  mutableStateOf(true)
    var currentPage: Int = 1
    var totalPages: Int = 1

    init {
        viewModelScope.launch {
            delay(100)
            getUserRulesList(userId = userId, page = currentPage)
        }
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getUserRulesList(userId = userId, page = currentPage + 1)
        }
    }

    private fun getUserRulesList(userId: Int, page: Int) {
        updateUseRulesState(DataState.Loading)
        viewModelScope.launch {
            getUserRulesUseCase.invoke(userId = userId, page = page, perPage = PER_PAGE)
                .onSuccess { result ->
                    updateUseRulesState(DataState.Success)
                    updateUseRulesList(result.data ?: emptyList())
                    currentPage = result.currentPage
                    totalPages = result.totalPages
                }
                .onFailure {
                    updateUseRulesState(DataState.Error(it.message ?: "Fetching user rules failed"))
                }
        }
    }
    private fun updateUseRulesState(state: DataState) {
        _userRulesState.update { it.copy(dataState = state) }
    }
    private fun updateUseRulesList(data: List<RuleData>) {
        _userRulesState.update { it.copy(rulesList = it.rulesList + data) }
    }

}


data class UserRulesState(
    val dataState: DataState = DataState.Loading,
    val rulesList: List<RuleData> = emptyList(),
)