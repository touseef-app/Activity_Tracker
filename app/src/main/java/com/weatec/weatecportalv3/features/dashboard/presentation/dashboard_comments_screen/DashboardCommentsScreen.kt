package com.weatec.weatecportalv3.features.dashboard.presentation.dashboard_comments_screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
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
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.ui.theme.LocalColors

@Composable
fun DashboardCommentsScreen(
    viewModel: DashboardCommentsViewModel = hiltViewModel(),
    userId: Int? = null,
    onBackClick: () -> Unit = {},
    onIncidentClick: (incidentId: Int, commentId: Int) -> Unit
) {

    val state by viewModel.incidentCommentsState.collectAsState()
    val listState = rememberLazyListState()
    val showDeleteDialog = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (state.commentsList.isEmpty()) {
            viewModel.userId = userId
            viewModel.loadDashboardComments()
        }
    }

    val scrollToIndex by viewModel.scrollToIndex.collectAsState()
    LaunchedEffect(scrollToIndex) {
        scrollToIndex?.let { index ->
            listState.animateScrollToItem(index)
            viewModel.clearScrollRequest()
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == state.commentsList.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }


    if (state.commentsState == DataState.Loading && state.commentsList.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight(),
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
//                CommentCard(item)
                DashboardCommentCard(
                    item,
                    isSelected = (item in viewModel.selectedComments),
                    onCheck = {
                        if (item in viewModel.selectedComments) {
                            viewModel.selectedComments.remove(item)
                        } else {
                            viewModel.selectedComments.add(item)
                        }
                    },
                    onIncidentClick = onIncidentClick
                )
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }

            if (state.commentsState == DataState.Loading && state.commentsList.isNotEmpty()) {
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

        if (state.commentsList.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_screens)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppOutlinedFilledButton(
                    modifier = Modifier.height(30.dp),
                    text = if (viewModel.selectedComments.isNotEmpty() && viewModel.selectedComments.containsAll(
                            state.commentsList
                        )
                    ) "Deselect All" else "Select All",
                    contentPadding = PaddingValues(vertical = 0.dp, horizontal = 8.dp),
                    textStyle = TextStyle(fontSize = 12.sp),
                    border = BorderStroke(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    if (viewModel.selectedComments.containsAll(state.commentsList)) {
                        viewModel.selectedComments.clear()
                    } else {
                        viewModel.selectedComments.clear()
                        viewModel.selectedComments.addAll(state.commentsList)
                    }
                }
                if (viewModel.selectedComments.isNotEmpty()) {
                    Text(
                        "${viewModel.selectedComments.size} comment(s) selected",
                        style = TextStyle(
                            color = LocalColors.current.textFieldHint,
                            fontSize = 12.sp
                        )
                    )
                }
                val enabled = viewModel.selectedComments.isNotEmpty()
                val color =
                    if (enabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.error.copy(
                        alpha = 0.3f
                    )
                AppOutlinedFilledButton(
                    text = "Dismiss Comments",
                    border = BorderStroke(
                        width = 2.dp,
                        color = color,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = color,
                        containerColor = Color.Transparent,
                    ),
                    modifier = Modifier.height(30.dp),
                    textStyle = TextStyle(
                        fontSize = 12.sp,
                        color = color
                    ),
                    contentPadding = PaddingValues(vertical = 0.dp, horizontal = 8.dp),
                    enabled = enabled
                ) {
                    showDeleteDialog.value = true
                }
            }
        }

        if (showDeleteDialog.value) {
            CustomAlertDialog(
                title = "Are you sure?",
                message = "Are you sure you want to dismiss ${viewModel.selectedComments.size} comment(s)?",
                actionTitle = "Yes",
                cancelTitle = "Cancel",
                actionColor = MaterialTheme.colorScheme.error,
                onAction = {
                    showDeleteDialog.value = false
                    viewModel.dismissComments(viewModel.selectedComments.map { it.commentId ?: 0 })
                },
                onCancel = {
                    showDeleteDialog.value = false
                }
            )
        }

        if (viewModel.showLoader.value) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Loader()
            }
        }
//        if (!openedFromDashboard){
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .shadow(
//                        elevation = 12.dp,
//                        clip = false
//                    )
//                    .background(MaterialTheme.colorScheme.surface)
//            ) {
//                Row(
//                    modifier = Modifier
//                        .padding(
//                            dimensionResource(R.dimen.padding_screens)
//                        ),
//                    horizontalArrangement = Arrangement.spacedBy(8.dp)
//                ) {
//                    FormTextField(
//                        value = comment,
//                        onValueChange = { comment = it },
//                        placeholder = "Add Comment",
//                        modifier = Modifier.weight(1f),
//                    )
//
//                    Button(
//                        colors = ButtonDefaults.buttonColors(
//                            containerColor = Color.Transparent,
//                            contentColor = MaterialTheme.colorScheme.onSurface
//                        ),
//                        contentPadding = PaddingValues(vertical = 0.dp),
//                        onClick = {
//
//                        }
//                    ) {
//                        Column(
//                            horizontalAlignment = Alignment.CenterHorizontally
//                        ) {
//                            Icon(
//                                Icons.AutoMirrored.Default.Send,
//                                contentDescription = null,
//                                modifier = Modifier.rotate(-40f)
//                            )
//                            Text("send")
//                        }
//                    }
//
//                }
//            }
//        }
    }
}

@Composable
fun DashboardCommentCard(
    commentData: CommentData,
    isSelected: Boolean,
    onCheck: (Boolean) -> Unit,
    onIncidentClick: (incidentId: Int, commentId: Int) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var isOverflow by remember { mutableStateOf(false) }
    val isDarkTheme = isSystemInDarkTheme()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        AppCheckbox(isSelected, onCheckedChange = onCheck)

        val cardColors =
            if (isDarkTheme)
                CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            else CardDefaults.elevatedCardColors()
        CustomElevatedCard(
            colors = cardColors,
            onClick = {
                onIncidentClick(commentData.linkedIncidentId ?: 0, commentData.commentId ?: 0)
            }
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                    .padding(
                        top = dimensionResource(R.dimen.padding_cards_content),
                        bottom = dimensionResource(R.dimen.padding_cards_content)
                    ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = commentData.incidentName ?: "",
                        icon = painterResource(id = R.drawable.ic_device_organization)
                    )
                    commentData.name?.let { name ->
                        IconAndTextRow(
                            modifier = Modifier.weight(1f),
                            text = name,
                            icon = painterResource(id = R.drawable.ic_name)
                        )
                    }
                    /*IconAndTextRow(
                        modifier = Modifier,
                        text = if (commentData.createdAt != null) formatDateString(
                            commentData.createdAt,
                            outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        ) else "N/A",
                        icon = painterResource(id = R.drawable.ic_clock)
                    )*/
                }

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
                        text = if (isExpanded) stringResource(R.string.show_less) else stringResource(
                            R.string.read_more
                        ),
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


//                Text(
//                    commentData.comment ?: "",
//                    maxLines = if (isExpanded) Int.MAX_VALUE else 3,
//                    style = TextStyle(
//                        fontFamily = primaryFontFamily,
//                        fontSize = 12.sp,
//                    )
//                )
//                if ((commentData.comment?.length ?: 0) > 200) {
//                    Text(
//                        text = if (isExpanded) stringResource(R.string.show_less) else stringResource(
//                            R.string.read_more
//                        ),
//                        color = MaterialTheme.colorScheme.primary,
//                        style = TextStyle(
//                            fontFamily = primaryFontFamily,
//                            fontSize = 12.sp,
//                        ),
//                        modifier = Modifier
//                            .clickable { isExpanded = !isExpanded }
//                            .padding(top = 4.dp)
//                    )
//                }
//            Row(
//                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                IconAndTextRow(
//                    modifier = Modifier,
//                    text = commentData.commentId.toString(),
//                    icon = painterResource(id = R.drawable.comment_id)
//                )
//                if (commentData.commentedBy != null) {
//                    IconAndTextRow(
//                        modifier = Modifier,
//                        text = commentData.commentedBy,
//                        icon = painterResource(id = R.drawable.ic_name)
//                    )
//                }
//                IconAndTextRow(
//                    modifier = Modifier,
//                    text = if (commentData.createdAt != null) formatDateString(
//                        commentData.createdAt,
//                        outputFormat = AppConstants.DATE_DISPLAY_FORMAT
//                    ) else "N/A",
//                    icon = painterResource(id = R.drawable.ic_clock)
//                )
//            }
            }
        }
    }
}

@Composable
fun CommentCard(commentData: CommentData) {
    var isExpanded by remember { mutableStateOf(false) }
    var isOverflow by remember { mutableStateOf(false) }
    CustomElevatedCard {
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
        DashboardCommentsScreen(
            onBackClick = {}, onIncidentClick = { _ ,_ ->})
    }
}