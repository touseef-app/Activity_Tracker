package com.weatec.weatecportalv3.features.incidents.presentation.preset_comments

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.incidents.data.PresetComment
import com.weatec.weatecportalv3.features.incidents.data.api.UpdatePresetCommentsOrderRequest
import com.weatec.weatecportalv3.features.incidents.domain.use_case.CreatePresetCommentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.DeletePresetCommentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetPresetCommentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdatePresetCommentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdatePresetCommentsOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class PresetCommentsViewModel @Inject constructor(
    private val getPresetCommentsUseCase: GetPresetCommentsUseCase,
    private val updatePresetCommentUseCase: UpdatePresetCommentUseCase,
    private val createPresetCommentUseCase: CreatePresetCommentUseCase,
    private val updatePresetCommentsOrderUseCase: UpdatePresetCommentsOrderUseCase,
    private val deletePresetCommentUseCase: DeletePresetCommentUseCase
) : ViewModel() {

    private var _dataState = MutableStateFlow(PresetCommentsState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()

    var newComment = mutableStateOf("")

    var commentForEdit = mutableStateOf<PresetComment?>(null)
    var commentForDelete = mutableStateOf<PresetComment?>(null)

    init {
        viewModelScope.launch {
            getPresetComments()
        }
    }

    private fun getPresetComments() {
//        if (_dataState.value.presetCommentsState == DataState.Idle) {
        viewModelScope.launch {
            setPresetCommentsState(DataState.Loading, _dataState.value.presetComments)
            getPresetCommentsUseCase.invoke().onSuccess {
                setPresetCommentsState(DataState.Success, it)
            }.onFailure {
                setPresetCommentsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
//        }
    }

    fun onMoveItem(from: Int, to: Int) {
        viewModelScope.launch {
            var list = _dataState.value.presetComments
            list = list.toMutableList().apply {
                add(to, removeAt(from))
            }
            list = list.mapIndexed { index, item -> item.copy(sortOrder = index + 1) }
            setPresetCommentsState(DataState.Success, list)
        }
    }

    fun updateOrder() {
        viewModelScope.launch {
            updatePresetCommentsOrderUseCase.invoke(
                UpdatePresetCommentsOrderRequest(
                    comments = _dataState.value.presetComments
                )
            ).onSuccess {
                getPresetComments()
            }.onFailure {
                setPresetCommentsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setPresetCommentsState(state: DataState, data: List<PresetComment>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(presetCommentsState = state, presetComments = data)
            }
        }
    }

    fun updateComment(comment: PresetComment) {
        viewModelScope.launch {
            setUpdateCommentState(DataState.Loading)
            updatePresetCommentUseCase.invoke(comment).onSuccess {
                setUpdateCommentState(DataState.Success)
                newComment.value = ""
                commentForEdit.value = null
                getPresetComments()
            }.onFailure {
                setUpdateCommentState(DataState.Error(it.message ?: ""))
            }
        }
    }

    fun deleteComment() {
        val comment = commentForDelete.value
        if (comment != null) {
            viewModelScope.launch {
                setUpdateCommentState(DataState.Loading)
                deletePresetCommentUseCase.invoke(comment).onSuccess {
                    setUpdateCommentState(DataState.Success)
                    commentForDelete.value = null
                    getPresetComments()
                }.onFailure {
                    setUpdateCommentState(DataState.Error(it.message ?: ""))
                }
            }
        }
    }

    fun createComment(comment: PresetComment) {
        viewModelScope.launch {
            setUpdateCommentState(DataState.Loading)
            createPresetCommentUseCase.invoke(comment).onSuccess {
                setUpdateCommentState(DataState.Success)
                newComment.value = ""
                getPresetComments()
            }.onFailure {
                setUpdateCommentState(DataState.Error(it.message ?: ""))
            }
        }
    }

    private suspend fun setUpdateCommentState(state: DataState) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(updateCommentState = state)
            }
        }
    }

}

data class PresetCommentsState(


    val presetCommentsState: DataState = DataState.Idle,
    val presetComments: List<PresetComment> = emptyList(),

    val updateCommentState: DataState = DataState.Idle,

    )