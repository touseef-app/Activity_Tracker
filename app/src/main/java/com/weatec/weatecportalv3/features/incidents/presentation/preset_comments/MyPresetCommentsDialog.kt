package com.weatec.weatecportalv3.features.incidents.presentation.preset_comments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.HapticFeedbackConstantsCompat
import androidx.core.view.ViewCompat
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.PresetCommentValidator
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.incidents.data.PresetComment
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun MyPresetCommentsDialog(
    viewModel: PresetCommentsViewModel,
    onPickedComment: (String) -> Unit,
    onBackClick: () -> Unit = {}
) {

    val dataState by viewModel.dataState.collectAsState()

    val selectedComments = remember { mutableStateListOf<PresetComment>() }
    val showDeleteDialog = remember { mutableStateOf(false) }

    val tintColor = LocalColors.current.textFieldHint

    val titleStyle = TextStyle(
        fontFamily = primaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = tintColor
    )

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        val focusManager = LocalFocusManager.current

        CustomElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(
                    top = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
                        .times(2.0f),
                    bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
                        .times(1.5f)
                ), shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_cards_content)),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(40.dp))

                    Text(
                        stringResource(R.string.my_comments_preset),
                        modifier = Modifier,
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    IconButton(
                        {
                            onBackClick()
                            viewModel.commentForEdit.value = null
                            viewModel.newComment.value = ""
                        }
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Add New Comment", style = titleStyle
                    )

                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                ) {
                    FormTextField(
                        value = viewModel.newComment.value,
                        onValueChange = {
                            viewModel.newComment.value = it
                        },
                        height = 100.dp,
                        multiLine = true,
                        validator = PresetCommentValidator(),
                    )

                    Row(Modifier.fillMaxWidth()) {
                        if(viewModel.commentForEdit.value != null){
                            AppOutlinedFilledButton(
                                text = stringResource(R.string.cancel),
                                modifier = Modifier.weight(1f)
                            ) {
                                viewModel.commentForEdit.value = null
                                viewModel.newComment.value = ""
                            }
                            Spacer(Modifier.width(10.dp))
                        }

                        TonalButton(
                            modifier = Modifier.weight(1f).height(dimensionResource(R.dimen.button_large_height)),
                            text = if (viewModel.commentForEdit.value != null) stringResource(R.string.update) else stringResource(
                                R.string.save
                            ), icon = {
                                if (dataState.updateCommentState == DataState.Loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp), color = Color.White
                                    )
                                }
                            }, iconAlignment = Alignment.CenterEnd
                        ) {
                            val comment = viewModel.commentForEdit.value
                            if (PresetCommentValidator().validate(viewModel.newComment.value).isValid) {
                                focusManager.clearFocus()
                                if (comment != null) {
                                    viewModel.updateComment(
                                        comment.copy(
                                            comment = viewModel.newComment.value, method = "PUT"
                                        )
                                    )
                                } else {
                                    viewModel.createComment(PresetComment(comment = viewModel.newComment.value))
                                }
                            }
                        }
                    }
                }

                val view = LocalView.current
                val lazyListState = rememberLazyListState()
                val reorderableLazyListState =
                    rememberReorderableLazyListState(lazyListState) { from, to ->
                        viewModel.onMoveItem(from.index, to.index)
                        ViewCompat.performHapticFeedback(
                            view, HapticFeedbackConstantsCompat.SEGMENT_FREQUENT_TICK
                        )
                    }
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    items(dataState.presetComments, key = { it.id ?: 0 }) { item ->
                        ReorderableItem(
                            reorderableLazyListState, key = item.id ?: 0
                        ) { isDragging ->
                            val isSelected = (item in selectedComments)
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppCheckbox(
                                    isSelected, onCheckedChange = {
                                        if (item in selectedComments) {
                                            selectedComments.remove(item)
                                        } else {
                                            selectedComments.add(item)
                                        }
                                    })
                                CommentCard(
                                    modifier = Modifier.weight(1f),
                                    commentData = item,
                                    onPickedComment = { onPickedComment(it.comment ?: "") },
                                    onEditComment = {
                                        viewModel.commentForEdit.value = it
                                        viewModel.newComment.value = it.comment ?: ""
                                    },
                                    onDeleteComment = {
                                        viewModel.commentForDelete.value = it
                                        showDeleteDialog.value = true
                                    })
                                IconButton(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .draggableHandle(
                                            onDragStarted = {
                                                ViewCompat.performHapticFeedback(
                                                    view,
                                                    HapticFeedbackConstantsCompat.GESTURE_START
                                                )
                                            },
                                            onDragStopped = {
                                                ViewCompat.performHapticFeedback(
                                                    view, HapticFeedbackConstantsCompat.GESTURE_END
                                                )
                                                viewModel.updateOrder()
                                            },
                                        ),
                                    onClick = {},
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_drag_handle),
                                        contentDescription = "Reorder"
                                    )
                                }
                            }
                        }
                    }

                    item {}
                }

                if (!dataState.presetComments.isEmpty()) {
                    AppFilledButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        text = stringResource(R.string.post_selected_comments),
                        enabled = !selectedComments.isEmpty()
                    ) {
                        onPickedComment(selectedComments.joinToString(" ") { it.comment ?: "" })
                    }
                }

            }
        }
    }

    if (showDeleteDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Delete",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                viewModel.deleteComment()
                showDeleteDialog.value = false
            },
            onCancel = {
                showDeleteDialog.value = false
            }
        )
    }
}

@Composable
private fun CommentCard(
    modifier: Modifier = Modifier,
    commentData: PresetComment,
    onPickedComment: (PresetComment) -> Unit,
    onDeleteComment: (PresetComment) -> Unit,
    onEditComment: (PresetComment) -> Unit,
) {
    CustomElevatedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {
            Text(
                commentData.comment ?: "", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 14.sp,
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = if (commentData.createdAt != null) formatDateString(
                        commentData.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "N/A",
                    icon = painterResource(id = R.drawable.ic_clock)
                )

                IconButton(onClick = { onEditComment(commentData) }) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        tint = LocalColors.current.textFieldHint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = { onDeleteComment(commentData) }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = {
                    onPickedComment(commentData)
                }) {
                    Icon(
                        Icons.AutoMirrored.Default.Send,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

            }
        }
    }
}