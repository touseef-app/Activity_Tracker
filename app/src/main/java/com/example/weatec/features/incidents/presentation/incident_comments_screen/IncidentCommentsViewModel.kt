package com.example.weatec.features.incidents.presentation.incident_comments_screen

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.use_case.GetIncidentCommentsUseCase
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.domain.use_case.GetUsersForUnreviewedFilterUseCase
import com.example.weatec.features.dashboard.domain.use_case.GetIncidentStatusWiseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IncidentCommentsViewModel @Inject constructor(
    private val getIncidentCommentsUseCase: GetIncidentCommentsUseCase,
): ViewModel() {

    private var _incidentCommentsState = MutableStateFlow(IncidentCommentsState())
    val incidentCommentsState = _incidentCommentsState.asStateFlow()
    var currentPage: Int = 1
    var totalPages: Int = 1

    init {
        getIncidentComments(1,10)
        Log.d("ViewModel", "DashboardViewModel init")

    }

    private fun updateCommentsList(data: List<CommentData>) {
        _incidentCommentsState.update { it.copy(commentsList = it.commentsList + data) }
    }
    private fun updateCommentsState(state: DataState) {
        _incidentCommentsState.update { it.copy(commentsState = state,) }
    }

    fun loadNextPage() {
        if (currentPage + 1 < totalPages) {
            currentPage += 1
            getIncidentComments(page = currentPage, perPage = 10)
        }
    }

    private fun getIncidentComments(page: Int, perPage: Int) {
        updateCommentsState(DataState.Loading)
        viewModelScope.launch(Dispatchers.IO) {
            getIncidentCommentsUseCase.invoke(page = page, perPage = perPage)
                .onSuccess {
                    updateCommentsState(DataState.Success)
                    updateCommentsList(it.data ?: emptyList())
                    totalPages = it.totalPages
                    currentPage = it.currentPage
                    Log.d("MainClass","getIncidentComments onSuccess ${it.data?.size}")
                }
                .onFailure {
                    updateCommentsState(DataState.Error(it.message ?: ""))
                    Log.d("MainClass","getIncidentComments onFailure $it, ${it.message}")
                }
        }
    }

}

data class IncidentCommentsState(
    val commentsState: DataState = DataState.Loading,
    val commentsList: List<CommentData> = emptyList(),
)