package com.example.weatec.features.dashboard.presentation.dashboard

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.CurrentUser
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.presentation.AppDropdown
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppTextButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.SearchTextField
import com.example.weatec.core.presentation.SelectableButton
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.drawer.presentation.DrawerController
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily
import com.example.weatec.core.presentation.Loader

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onSearchUserClick: (String) -> Unit,
    onOpenIncidentsClick: () -> Unit,
    onViewCommentsClick: () -> Unit,
    onOpenLocalIncidents: (String) -> Unit,
) {

    val dashboardState by viewModel.dashboardState.collectAsState()
    val user by AppState.currentUser.collectAsState()

    val context = LocalContext.current as ComponentActivity
    val isDarkTheme = isSystemInDarkTheme()
    val surfaceColor = MaterialTheme.colorScheme.surface.toArgb()


    DisposableEffect(Unit) {
        context.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = if (isDarkTheme) SystemBarStyle.dark(
                surfaceColor
            ) else SystemBarStyle.light(surfaceColor, surfaceColor)
        )
        onDispose {
            context.enableEdgeToEdge(
                statusBarStyle = if (isDarkTheme) SystemBarStyle.dark(
                    surfaceColor
                ) else SystemBarStyle.light(
                    android.graphics.Color.WHITE,
                    android.graphics.Color.WHITE
                ),
                navigationBarStyle = if (isDarkTheme) SystemBarStyle.dark(
                    surfaceColor
                ) else SystemBarStyle.light(Color.White.toArgb(), Color.White.toArgb())
            )
        }
    }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Column(
                modifier = Modifier
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                SearchUserView(
                    viewModel,
                    onSearchUserClick = { name -> onSearchUserClick(name) })

                WelcomeBanner(user = user)

            }
        }

        LazyColumn(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            item {
                IncidentOptions(state = dashboardState, onOpenLocalIncidents)
            }
            item {
                UnreviewedIncidentReport(viewModel, state = dashboardState)
            }

            item {
                AppFilledButton(
                    Modifier.fillMaxWidth(),
                    stringResource(id = R.string.open_incidents),
                ) {
                    onOpenIncidentsClick()
                }
            }

            item {
                CommentsHeaderView(onViewCommentsClick)
            }

            if (dashboardState.commentsState == DataState.Loading) {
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
            } else {
                items(dashboardState.commentsList) { item ->
                    CommentCard(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
        }
    }

}

@Composable
private fun CommentsHeaderView(onViewCommentsClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(id = R.string.comments_header), style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            AppTextButton(
                text = stringResource(id = R.string.view_more),
                onClick = {
                    onViewCommentsClick()
                }
            )

        }

    }
}

@Composable
private fun CommentCard(item: CommentData) {
    var isExpanded by remember { mutableStateOf(false) }

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                .padding(top = dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {
            Text(
                item.comment ?: "",
                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
                )
            )
            if ((item.comment?.length ?: 0) > 200) {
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(
                    modifier = Modifier,
                    text = item.name ?: "",
                    icon = painterResource(id = R.drawable.ic_name)
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = item.commentId.toString(),
                    icon = painterResource(id = R.drawable.comment_id)
                )
            }
        }
    }
}

@Composable
private fun WelcomeBanner(user: CurrentUser?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Text(
            "Hello ${user?.name ?: ""}!", modifier = Modifier.padding(16.dp), style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun SearchUserView(viewModel: DashboardViewModel, onSearchUserClick: (String) -> Unit) {

    val drawerController = LocalDrawerController.current

    NavBar(
        background = MaterialTheme.colorScheme.tertiaryContainer,
        showDivider = false,
        leftIcon = painterResource(id = R.drawable.hamburger),
        leftIconTint = Color.White,
        onLeftClick = {
            drawerController.open()
        },
        rightView = {
            val focusManager = LocalFocusManager.current
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                SearchTextField(
                    modifier = Modifier.weight(1f),
                    viewModel.userSearchQuery.value,
                    { viewModel.userSearchQuery.value = it },
                    placeholder = stringResource(id = R.string.search_user),
                )

                ActionButton(
                    "Search",
                    enabled = !viewModel.userSearchQuery.value.isEmpty()
                ) {
                    onSearchUserClick(viewModel.userSearchQuery.value)
                    focusManager.clearFocus()
                    viewModel.onSearchClick()
                }
            }
        }
    )

}

@Composable
private fun IncidentOptions(state: DashboardState, onOpenIncidents: (String) -> Unit) {

    CustomElevatedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.padding_cards_content)),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.waiting_wmrc),
                icon = R.drawable.dash_wmrc,
                badge = state.statusWiseIncidents?.waitingForWMRCCount ?: 0
            ) {
                onOpenIncidents("WaitingForWMRC")
            }
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.waiting_deacon),
                icon = R.drawable.dash_deacon,
                badge = state.statusWiseIncidents?.waitingForDeaconCount ?: 0
            ) {
                onOpenIncidents("WaitingForDeacon")
            }
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.waiting_admin),
                icon = R.drawable.dash_admin,
                badge = state.statusWiseIncidents?.waitingForAdminCount ?: 0
            ) {
                onOpenIncidents("WaitingForAdmin")
            }
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.unreviewed_flags),
                icon = R.drawable.dash_flags,
                badge = state.statusWiseIncidents?.openCount ?: 0
            ) {
                onOpenIncidents("OPEN")
            }
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.awaiting_comments),
                icon = R.drawable.dash_comments,
                badge = state.statusWiseIncidents?.awaitingUserCommentCount ?: 0
            ) {
                onOpenIncidents("AwaitingUserComment")
            }
        }
    }

}

@Composable
private fun UnreviewedIncidentReport(viewModel: DashboardViewModel, state: DashboardState) {
    val isDarkTheme = isSystemInDarkTheme()
    val color =
        if (isDarkTheme) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
    CustomElevatedCard(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_cards_content))
        ) {
            Text(
                stringResource(id = R.string.unreviewed_incident_reports), style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = color
                ), modifier = Modifier
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                AppDropdown(
                    options = state.unreviewedFilterUsersList,
                    selectedOption = viewModel.incidentReportSelectedUser.value,
                    onOptionSelected = { viewModel.incidentReportSelectedUser.value = it },
                    getLabel = { it.name ?: "" },
                    placeholder = stringResource(id = R.string.select_placeholder),
                    modifier = Modifier.weight(1f),
                    height = 40.dp,
                    borderColor = color,
                    backgroundColor = Color.Transparent,
                    textStyle = TextStyle(
                        color = color,
                        fontSize = 12.sp
                    ),
                    placeholderTextStyle = TextStyle(
                        color = color,
                        fontSize = 12.sp
                    ),
                    isLoading = state.unreviewedFilterUsersState == DataState.Loading,
                    onClearDropDown = {},
                )

                ActionButton(
                    stringResource(id = R.string.view_reports),
                    MaterialTheme.colorScheme.primaryContainer,
                    viewModel.incidentReportSelectedUser.value != null
                ) {
                    viewModel.onViewReportClick()
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    fillColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val color =
        if (isDarkTheme) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
    OutlinedButton(
        onClick,
        modifier = Modifier.height(30.dp),
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = fillColor,
            disabledContainerColor = fillColor.copy(0.3f)
        ),
        border = BorderStroke(
            0.5.dp,
            if (enabled) color else MaterialTheme.colorScheme.onSurface.copy(
                0.3f
            )
        ),
    ) {
        Text(
            text, style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                textAlign = TextAlign.Center,
                color = if (enabled) color else MaterialTheme.colorScheme.onSurface.copy(
                    0.3f
                )
            )
        )
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }
    WeatecTheme {
        CompositionLocalProvider(LocalDrawerController provides drawerController) {
            DashboardScreen(
                onSearchUserClick = {},
                onOpenIncidentsClick = {},
                onViewCommentsClick = {},
                onOpenLocalIncidents = {})
        }
    }
}