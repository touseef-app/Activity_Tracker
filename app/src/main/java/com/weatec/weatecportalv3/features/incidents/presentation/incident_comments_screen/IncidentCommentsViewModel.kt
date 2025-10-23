package com.weatec.weatecportalv3.features.incidents.presentation.incident_comments_screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentCommentsDashboardUseCase
import com.weatec.weatecportalv3.core.utils.AppConstants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IncidentCommentsViewModel @Inject constructor(
    private val getIncidentCommentsUseCase: GetIncidentCommentsDashboardUseCase,
) : ViewModel() {

    private var _incidentCommentsState = MutableStateFlow(IncidentCommentsState())
    val incidentCommentsState = _incidentCommentsState.asStateFlow()
    var currentPage: Int = 0
    var totalPages: Int = 1

    init {
        getIncidentComments(1)
        Log.d("ViewModel", "DashboardViewModel init")

    }

    private fun updateCommentsList(data: List<CommentData>) {
        _incidentCommentsState.update { it.copy(commentsList = it.commentsList + data) }
    }

    private fun updateCommentsState(state: DataState) {
        _incidentCommentsState.update { it.copy(commentsState = state) }
    }

    fun loadNextPage() {
        if (currentPage + 1 < totalPages && incidentCommentsState.value.commentsState != DataState.Loading) {
            getIncidentComments(page = currentPage + 1)
        }
    }

    private fun getIncidentComments(page: Int) {
        updateCommentsState(DataState.Loading)
        viewModelScope.launch(Dispatchers.IO) {
            getIncidentCommentsUseCase.invoke(page = page, perPage = AppConstants.PER_PAGE)
                .onSuccess {
                    updateCommentsState(DataState.Success)
                    updateCommentsList(it.data ?: emptyList())
                    totalPages = it.totalPages
                    currentPage = it.currentPage
                }
                .onFailure {
                    updateCommentsState(DataState.Error(it.message ?: ""))
                }
        }
    }

}

data class IncidentCommentsState(
    val commentsState: DataState = DataState.Loading,
    val commentsList: List<CommentData> = emptyList(),
)