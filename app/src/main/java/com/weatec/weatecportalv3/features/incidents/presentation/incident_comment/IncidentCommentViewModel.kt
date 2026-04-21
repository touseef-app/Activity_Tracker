package com.weatec.weatecportalv3.features.incidents.presentation.incident_comment

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.incidents.domain.use_case.AddIncidentCommentUseCase
import com.weatec.weatecportalv3.features.incidents.navigation.DeepLinkCommentOnIncident
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IncidentCommentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addIncidentCommentUseCase: AddIncidentCommentUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var newComment = mutableStateOf<String>("")

    private var _incidentId: Int? = null
    val incidentId: Int?
        get() = _incidentId
    private var _contactLinkId: Int? = null
    val contactLinkId: Int?
        get() = _contactLinkId

    init {
        val deepLinkDetails = runCatching { savedStateHandle.toRoute<DeepLinkCommentOnIncident>() }.getOrNull()
        if (deepLinkDetails != null) {
            _incidentId = deepLinkDetails.incidentId
            _contactLinkId = deepLinkDetails.contactLinkId
        }
    }

    fun addIncidentComment() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            addIncidentCommentUseCase.invoke(
                comment = newComment.value,
                incidentId = _incidentId ?: -1,
                contactLinkId = _contactLinkId.toString()
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Comment added successfully."))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

}
