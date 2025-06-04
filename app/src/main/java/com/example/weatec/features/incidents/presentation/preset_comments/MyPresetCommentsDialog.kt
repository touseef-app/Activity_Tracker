package com.example.weatec.features.incidents.presentation.preset_comments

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.features.incidents.data.PresetComment
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun MyPresetCommentsDialog(
    viewModel: PresetCommentsViewModel,
    onPickedComment: (String) -> Unit,
    onBackClick: () -> Unit = {}
) {

    val dataState by viewModel.dataState.collectAsState()

    val selectedComments = remember { mutableStateListOf<PresetComment>() }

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
                        onBackClick,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }


                val notes = remember { mutableStateOf("") }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Add New Comment", style = titleStyle
                    )

                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppTextField(
                        notes.value,
                        { notes.value = it },
                        height = 100.dp,
                        multiLine = true,
                        borderColor = tintColor,
                        textStyle = TextStyle(
                            fontSize = 12.sp, color = tintColor
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    AppFilledButton(text = stringResource(R.string.save)) {

                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    items(dataState.presetComments.size) { index ->
                        val item = dataState.presetComments[index]
                        val isSelected = (item in selectedComments)
                        Row {
                            AppCheckbox(
                                isSelected, onCheckedChange = {
                                    if (item in selectedComments) {
                                        selectedComments.remove(item)
                                    } else {
                                        selectedComments.add(item)
                                    }
                                })
                            Column {
                                CommentCard(item, onPickedComment)
                                if (index < dataState.presetComments.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    item {}
                }

            }
        }
    }
}

@Composable
private fun CommentCard(commentData: PresetComment, onPickedComment: (String) -> Unit) {

    Column(
        modifier = Modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
    ) {
        Text(
            commentData.comment ?: "",
            style = TextStyle(
                fontFamily = primaryFontFamily,
                fontSize = 14.sp,
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconAndTextRow(
                modifier = Modifier.weight(1f),
                text = if (commentData.createdAt != null) formatDateString(
                    commentData.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                ) else "N/A",
                icon = painterResource(id = R.drawable.ic_clock)
            )

            IconButton(onClick = {}) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    tint = LocalColors.current.textFieldHint,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = {}) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = {
                onPickedComment(commentData.comment ?: "")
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