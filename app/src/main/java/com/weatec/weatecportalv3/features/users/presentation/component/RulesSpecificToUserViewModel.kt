package com.weatec.weatecportalv3.features.users.presentation.component

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.users.data.RuleData
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUserRulesUseCase
import com.weatec.weatecportalv3.core.utils.AppConstants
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
            getUserRulesList(page = currentPage)
        }
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getUserRulesList(page = currentPage + 1)
        }
    }

    private fun getUserRulesList(page: Int) {
        updateUseRulesState(DataState.Loading)
        viewModelScope.launch {
            getUserRulesUseCase.invoke(userId = userId, page = page, perPage = AppConstants.PER_PAGE)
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