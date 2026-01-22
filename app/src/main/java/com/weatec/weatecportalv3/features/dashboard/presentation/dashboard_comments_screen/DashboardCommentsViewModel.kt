package com.weatec.weatecportalv3.features.dashboard.presentation.dashboard_comments_screen

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentCommentsDashboardUseCase
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.features.dashboard.data.api.DismissCommentsRequest
import com.weatec.weatecportalv3.features.dashboard.domain.use_case.DismissCommentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetUserIncidentCommentsDashboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardCommentsViewModel @Inject constructor(
    private val getIncidentCommentsUseCase: GetIncidentCommentsDashboardUseCase,
    private val getUserIncidentCommentsDashboardUseCase: GetUserIncidentCommentsDashboardUseCase,
    private val dismissCommentsUseCase: DismissCommentsUseCase,
) : ViewModel() {

    private var _incidentCommentsState = MutableStateFlow(IncidentCommentsState())
    val incidentCommentsState = _incidentCommentsState.asStateFlow()
    var currentPage: Int = 0
    var totalPages: Int = 1
    var userId: Int? = null
    var perPage = AppConstants.PER_PAGE
    val selectedComments = mutableStateListOf<CommentData>()
    val showLoader = mutableStateOf(false)

    init {
//        getIncidentComments(1)
        Log.d("ViewModel", "DashboardViewModel init")

    }

    private fun updateCommentsList(data: List<CommentData>) {
        _incidentCommentsState.update { it.copy(commentsList = data) }
    }

    private fun updateCommentsState(state: DataState) {
        _incidentCommentsState.update { it.copy(commentsState = state) }
    }

    suspend fun loadDashboardComments() {
        currentPage = 1
        selectedComments.clear()
        updateCommentsList(emptyList())
        getIncidentComments(1)
    }

    suspend fun loadNextPage() {
        if (currentPage + 1 < totalPages && incidentCommentsState.value.commentsState != DataState.Loading) {
            getIncidentComments(page = currentPage + 1)
        }
    }

    private suspend fun getIncidentComments(page: Int) {
        updateCommentsState(DataState.Loading)
//        viewModelScope.launch(Dispatchers.IO) {
            if (userId != null) {
                getUserIncidentCommentsDashboardUseCase.invoke(
                    page = page, perPage = perPage,
                    userId = userId!!
                )
                    .onSuccess {
                        updateCommentsState(DataState.Success)
                        updateCommentsList(
                            incidentCommentsState.value.commentsList + (it.data ?: emptyList())
                        )
                        totalPages = it.totalPages
                        currentPage = it.currentPage
                    }
                    .onFailure {
                        updateCommentsState(DataState.Error(it.message ?: ""))
                    }
            } else {
                getIncidentCommentsUseCase.invoke(page = page, perPage = perPage)
                    .onSuccess {
                        updateCommentsState(DataState.Success)
                        updateCommentsList(
                            incidentCommentsState.value.commentsList + (it.data ?: emptyList())
                        )
                        totalPages = it.totalPages
                        currentPage = it.currentPage
                    }
                    .onFailure {
                        updateCommentsState(DataState.Error(it.message ?: ""))
                    }
            }
//        }
    }

    fun dismissComments(commentIds: List<Int>) {
        updateCommentsState(DataState.Loading)
        viewModelScope.launch(Dispatchers.IO) {
            showLoader.value = true
            dismissCommentsUseCase.invoke(DismissCommentsRequest(commentIds))
                .onSuccess {
                    showLoader.value = false
                    loadDashboardComments()
                }
                .onFailure {
                    showLoader.value = false
                    updateCommentsState(DataState.Error(it.message ?: ""))
                }
        }
    }

    // Expose target index (could also be SharedFlow if it's one-time event)
    private val _scrollToIndex = MutableStateFlow<Int?>(null)
    val scrollToIndex: StateFlow<Int?> = _scrollToIndex

    fun requestScrollTo(index: Int) {
        _scrollToIndex.value = index
    }
    // optional: clear after consumed if you don’t want repeated scrolls
    fun clearScrollRequest() {
        _scrollToIndex.value = null
    }

}

data class IncidentCommentsState(
    val commentsState: DataState = DataState.Loading,
    val commentsList: List<CommentData> = emptyList(),
)