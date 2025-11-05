package com.weatec.weatecportalv3.features.incidents.presentation.incident_comments_screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.formatDateString

@Composable
fun IncidentCommentsScreen(
    openedFromDashboard: Boolean,
    viewModel: IncidentCommentsViewModel = hiltViewModel(),
    onCommentClick: (Int) -> Unit,
    onBackClick: () -> Unit = {}
) {

    val state by viewModel.incidentCommentsState.collectAsState()
    val listState = rememberLazyListState()
    var comment by remember { mutableStateOf("") }


    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == state.commentsList.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }


    if (state.commentsState == DataState.Loading && viewModel.currentPage < 1) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            ,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.comments), onLeftClick = {
            onBackClick()
        })

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            item {}

            items(state.commentsList) { item ->
                CommentCard(item, onCommentClick = { onCommentClick(it) })
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }

            if (state.commentsState == DataState.Loading && viewModel.currentPage > 1) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }
                }
            }

            item {}
        }
        AnimatedVisibility(
            visible = (state.commentsState != DataState.Loading && state.commentsList.isEmpty()),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NoContentView(
                "There are no records to display",
                icon = null,
            )
        }

        if (!openedFromDashboard){
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        clip = false
                    )
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .padding(
                            dimensionResource(R.dimen.padding_screens)
                        ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FormTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        placeholder = "Add Comment",
                        modifier = Modifier.weight(1f),
                    )

                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        contentPadding = PaddingValues(vertical = 0.dp),
                        onClick = {

                        }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.AutoMirrored.Default.Send,
                                contentDescription = null,
                                modifier = Modifier.rotate(-40f)
                            )
                            Text("send")
                        }
                    }

                }
            }
        }
    }
}

@Composable
fun CommentCard(commentData: CommentData, onCommentClick: (Int) -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    var isOverflow by remember { mutableStateOf(false) }
    CustomElevatedCard(onClick = {
        commentData.linkedIncidentId?.let{
            onCommentClick(commentData.linkedIncidentId)
        }
    }) {
        Column(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                .padding(top = dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {
            Text(
                commentData.comment ?: "",
                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
                ),
                onTextLayout = { textLayoutResult ->
                    if (textLayoutResult.hasVisualOverflow) {
                        isOverflow = true
                    }
                }
            )
            if (isOverflow || isExpanded) {
                Text(
                    text = if (isExpanded) stringResource(R.string.show_less) else stringResource(R.string.read_more),
                    color = MaterialTheme.colorScheme.primary,
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontSize = 12.sp,
                    ),
                    modifier = Modifier
                        .clickable { isExpanded = !isExpanded }
                        .padding(top = 4.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(
                    modifier = Modifier,
                    text = commentData.commentId.toString(),
                    icon = painterResource(id = R.drawable.comment_id)
                )
                if (commentData.commentedBy != null) {
                    IconAndTextRow(
                        modifier = Modifier,
                        text = commentData.commentedBy,
                        icon = painterResource(id = R.drawable.ic_name)
                    )
                }
                IconAndTextRow(
                    modifier = Modifier,
                    text = if (commentData.createdAt != null) formatDateString(
                        commentData.createdAt,
                        outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "N/A",
                    icon = painterResource(id = R.drawable.ic_clock)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        IncidentCommentsScreen(
            false,
            onCommentClick = {},
            onBackClick = {})
    }
}