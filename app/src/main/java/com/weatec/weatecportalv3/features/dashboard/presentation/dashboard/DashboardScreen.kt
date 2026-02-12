package com.weatec.weatecportalv3.features.dashboard.presentation.dashboard


import android.R.attr.navigationBarColor
import android.R.attr.statusBarColor
import android.app.Activity
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.api.CurrentUser
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.presentation.AppDropdown
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppTextButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.SearchTextField
import com.weatec.weatecportalv3.core.presentation.SelectableButton
import com.weatec.weatecportalv3.features.drawer.presentation.DrawerController
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import com.weatec.weatecportalv3.core.presentation.Loader
import androidx.compose.ui.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.core.view.WindowCompat
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.NoContentView

import com.weatec.weatecportalv3.features.dashboard.data.api.DaySeries
import com.weatec.weatecportalv3.features.dashboard.data.api.UnreviewedIncidentsReportResponse
import com.weatec.weatecportalv3.features.dashboard.presentation.dashboard_comments_screen.DashboardCommentCard
import com.weatec.weatecportalv3.features.dashboard.presentation.dashboard_comments_screen.DashboardCommentsViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.components.IncidentInfoCard
import com.weatec.weatecportalv3.ui.theme.DeepAquaText
import com.weatec.weatecportalv3.ui.theme.LocalColors
import kotlinx.coroutines.launch
import kotlin.collections.listOf

//@Composable
//fun SystemBarsPerScreen(
//    statusBarColor: Color,
//    navigationBarColor: Color,
//    lightStatusBarIcons: Boolean,    // true = dark icons, false = white icons
//    lightNavigationBarIcons: Boolean,
//    resetOnDispose: Boolean = true,  // reset to default when leaving
//    defaultStatusBarColor: Color = Color.White,
//    defaultNavigationBarColor: Color = Color.White,
//    defaultLightStatusBarIcons: Boolean = true,
//    defaultLightNavigationBarIcons: Boolean = true
//) {
//    val activity = LocalContext.current as Activity
//    val window = activity.window
//
//    DisposableEffect(statusBarColor, navigationBarColor, lightStatusBarIcons, lightNavigationBarIcons) {
//        val controller = WindowCompat.getInsetsController(window, window.decorView)
//
//        // Apply current screen colors/icons
//        controller.isAppearanceLightStatusBars = lightStatusBarIcons
//        controller.isAppearanceLightNavigationBars = lightNavigationBarIcons
//
//        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
//            window.statusBarColor = statusBarColor.toArgb()
//            window.navigationBarColor = navigationBarColor.toArgb()
//        }
//
//        onDispose {
//            if (resetOnDispose) {
//                // Reset to default when leaving screen
//                controller.isAppearanceLightStatusBars = defaultLightStatusBarIcons
//                controller.isAppearanceLightNavigationBars = defaultLightNavigationBarIcons
//
//                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
//                    window.statusBarColor = defaultStatusBarColor.toArgb()
//                    window.navigationBarColor = defaultNavigationBarColor.toArgb()
//                }
//            }
//        }
//    }
//}

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    commentsViewModel: DashboardCommentsViewModel = hiltViewModel(),
    userId: Int? = null,
    onSearchUserClick: (String) -> Unit,
    onOpenIncidentsClick: () -> Unit,
    onViewCommentsClick: () -> Unit,
    onOpenLocalIncidents: (String) -> Unit,
    onIncidentClick: (incidentId: Int, commentId: Int?) -> Unit,
    onViewMoreIncidentClick: () -> Unit
) {

    val scrollState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val dashboardState by viewModel.dashboardState.collectAsState()
    val user by AppState.currentUser.collectAsState()

    val commentsState by commentsViewModel.incidentCommentsState.collectAsState()
    val showDeleteDialog = remember { mutableStateOf(false) }

    val context = LocalContext.current as ComponentActivity
    val isDarkTheme = isSystemInDarkTheme()
    val surfaceColor = MaterialTheme.colorScheme.surface.toArgb()

    LaunchedEffect(Unit) {
        if (commentsState.commentsList.isEmpty()) {
            commentsViewModel.userId = userId
            commentsViewModel.loadDashboardComments()
        }
    }

//    SystemBarsPerScreen(
//        statusBarColor = Color.Black,
//        navigationBarColor = if (isDarkTheme) Color.Black else Color.White,
//        lightStatusBarIcons = false,  // false = white icons
//        lightNavigationBarIcons = !isDarkTheme,
//        resetOnDispose = true,        // revert when leaving
//        defaultStatusBarColor = Color.Black,
//        defaultNavigationBarColor = Color.Black,
//        defaultLightStatusBarIcons = !isDarkTheme,
//        defaultLightNavigationBarIcons = !isDarkTheme
//    )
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

                if (userId != null) {
                    val drawerController = LocalDrawerController.current
                    NavBar(
                        title = "Dashboard",
                        titleStyle = TextStyle(
                            color = Color.White
                        ),
                        background = MaterialTheme.colorScheme.tertiaryContainer,
                        showDivider = false,
                        leftIcon = painterResource(id = R.drawable.hamburger),
                        leftIconTint = Color.White,
                        onLeftClick = {
                            drawerController.open()
                        },
                    )
                } else {
                    SearchUserView(
                        viewModel,
                        onSearchUserClick = { name -> onSearchUserClick(name) })
                }
                WelcomeBanner(user = user)

            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            state = scrollState,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            if (userId != null) {
                item {
                    DashboardHeaderView(
                        "My Incidents",
                        { onViewMoreIncidentClick() },
                        commentsState.commentsList.isNotEmpty()
                    )
                }
                if (dashboardState.incidentsState == DataState.Loading) {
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
                    items(dashboardState.incidentsList) { item ->
                        IncidentInfoCard(item) {
                            onIncidentClick(item.incidentId ?: -1, null)
                        }
                    }
                }
            } else {
                if (PermissionsManager.canViewModule(Module.Dashboard.Statistics)) {
                    item {
                        IncidentOptions(state = dashboardState, onOpenLocalIncidents)
                    }
                }

                item {
                    UnreviewedIncidentReport(
                        viewModel, state = dashboardState,
                        onViewReportClick = {
                            coroutineScope.launch {
                                val lastIndex = scrollState.layoutInfo.totalItemsCount - 1
                                if (lastIndex >= 0) {
                                    scrollState.animateScrollToItem(lastIndex)
                                }
                            }
                            viewModel.getUnreviewedIncidentsReport()
                        })
                }

                if (PermissionsManager.canViewModule(Module.Dashboard.OpenIncidents)) {
                    item {
                        AppFilledButton(
                            Modifier.fillMaxWidth(),
                            stringResource(id = R.string.open_incidents),
                        ) {
                            onOpenIncidentsClick()
                        }
                    }
                }
            }

            item {
                DashboardHeaderView(
                    if (userId != null) stringResource(id = R.string.my_comments_header) else stringResource(
                        id = R.string.comments_header
                    ),
                    onViewCommentsClick,
                    commentsState.commentsList.isNotEmpty()
                )
            }

            if (commentsState.commentsState == DataState.Loading) {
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
                items(commentsState.commentsList.take(10)) { item ->
                    DashboardCommentCard(
                        item,
                        isSelected = (item in commentsViewModel.selectedComments),
                        onCheck = {
                            if (item in commentsViewModel.selectedComments) {
                                commentsViewModel.selectedComments.remove(item)
                            } else {
                                commentsViewModel.selectedComments.add(item)
                            }
                        },
                        onIncidentClick = onIncidentClick
                    )
                }
            }
            item {
                AnimatedVisibility(
                    visible = (commentsState.commentsState != DataState.Loading && commentsState.commentsList.isEmpty()),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    NoContentView(
                        "There are no records to display",
                        icon = null,
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }

            if (dashboardState.unreviewedIncidentsReportState == DataState.Loading) {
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
            if (dashboardState.unreviewedIncidentsReportState == DataState.Success) {


                item {
                    IncidentsReportView(dashboardState.unreviewedIncidentsReport)
                    /*val exampleData = listOf(0.2f, 0.4f, 0.1f, 0.3f, 0.7f, 0.6f, 0.9f, 1.0f, 0.8f, 0.5f, 0.3f, 0.6f)

                    Column(Modifier.fillMaxWidth().height(400.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        MonthlyLineGraph(data = exampleData)
                    }
                    Spacer(modifier = Modifier.padding(5.dp))*/
                }
            }
        }

        AnimatedVisibility(
            visible = commentsViewModel.selectedComments.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_screens)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppOutlinedFilledButton(
                    modifier = Modifier.height(30.dp),
                    text = if (commentsViewModel.selectedComments.isNotEmpty() && commentsViewModel.selectedComments.containsAll(
                            commentsState.commentsList
                        )
                    ) "Deselect All" else "Select All",
                    contentPadding = PaddingValues(vertical = 0.dp, horizontal = 8.dp),
                    textStyle = TextStyle(fontSize = 12.sp),
                    border = BorderStroke(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    if (commentsViewModel.selectedComments.containsAll(commentsState.commentsList)) {
                        commentsViewModel.selectedComments.clear()
                    } else {
                        commentsViewModel.selectedComments.clear()
                        commentsViewModel.selectedComments.addAll(commentsState.commentsList)
                    }
                }
                Text(
                    "${commentsViewModel.selectedComments.size} comment(s) selected",
                    style = TextStyle(
                        color = LocalColors.current.textFieldHint,
                        fontSize = 13.sp
                    )
                )
                AppOutlinedFilledButton(
                    text = "Dismiss Comments",
                    border = BorderStroke(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.error,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                        containerColor = Color.Transparent,
                    ),
                    modifier = Modifier.height(30.dp),
                    textStyle = TextStyle(
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    ),
                    contentPadding = PaddingValues(vertical = 0.dp, horizontal = 8.dp),
                ) {
                    showDeleteDialog.value = true
                }
            }
        }

        if (showDeleteDialog.value) {
            CustomAlertDialog(
                title = "Are you sure?",
                message = "Are you sure you want to dismiss ${commentsViewModel.selectedComments.size} comment(s)?",
                actionTitle = "Yes",
                cancelTitle = "Cancel",
                actionColor = MaterialTheme.colorScheme.error,
                onAction = {
                    showDeleteDialog.value = false
                    commentsViewModel.dismissComments(commentsViewModel.selectedComments.map {
                        it.commentId ?: 0
                    })
                },
                onCancel = {
                    showDeleteDialog.value = false
                }
            )
        }
    }

}

@Composable
fun DashboardHeaderView(title: String, onViewCommentsClick: () -> Unit, showViewMore: Boolean) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title, style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            if (showViewMore) {
                AppTextButton(
                    text = stringResource(id = R.string.view_more),
                    onClick = {
                        onViewCommentsClick()
                    }
                )
            }

        }

    }
}

@Composable
private fun IncidentsReportView(data: UnreviewedIncidentsReportResponse?) {
    Column {

        Text(
            stringResource(id = R.string.unreviewed_incident_report), style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_20)))

        IncidentReportCard("Today", data?.reportData?.todayIncidents ?: 0)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))
        IncidentReportCard("Yesterday", data?.reportData?.yesterdayIncidents ?: 0)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))
        IncidentReportCard("Last 7 Days", data?.reportData?.last7DaysIncidents ?: 0)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))
        IncidentReportCard("Last 30 Days", data?.reportData?.last30DaysIncidents ?: 0)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))


//        val exampleData = listOf(0.2f, 0.4f, 0.1f, 0.3f, 0.7f, 0.6f, 0.9f, 1.0f, 0.8f, 0.5f, 0.3f, 0.6f)

        Column(
            Modifier
                .fillMaxWidth()
                .height(400.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LineGraph(
                listData = data?.chartData?.monthSeries ?: emptyList(), /*data = exampleData*/
                ySteps = listOf(5f, 10f, 15f, 20f, 25f),
                yRange = 25f,
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))
        Column(
            Modifier
                .fillMaxWidth()
                .height(410.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LineGraph(
                listData = data?.chartData?.daySeries ?: emptyList(), /*data = exampleData*/
                ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f),
                yRange = 1f
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))

    }
}

@Composable
private fun IncidentReportCard(duration: String, numberOfIncidents: Int) {

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = duration,
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                Text(
                    text = numberOfIncidents.toString(),
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

            }
        }
    }
}
//@Composable
//private fun CommentCard(item: CommentData) {
//    var isExpanded by remember { mutableStateOf(false) }
//
//    CustomElevatedCard {
//        Column(
//            modifier = Modifier
//                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
//                .padding(top = dimensionResource(R.dimen.padding_cards_content)),
//            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
//        ) {
//            Text(
//                item.comment ?: "",
//                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
//                style = TextStyle(
//                    fontFamily = primaryFontFamily,
//                    fontSize = 12.sp,
//                )
//            )
//            if ((item.comment?.length ?: 0) > 200) {
//                Text(
//                    text = if (isExpanded) stringResource(R.string.show_less) else stringResource(R.string.read_more),
//                    color = MaterialTheme.colorScheme.primary,
//                    style = TextStyle(
//                        fontFamily = primaryFontFamily,
//                        fontSize = 12.sp,
//                    ),
//                    modifier = Modifier
//                        .clickable { isExpanded = !isExpanded }
//                        .padding(top = 4.dp)
//                )
//            }
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                IconAndTextRow(
//                    modifier = Modifier,
//                    text = item.name ?: "",
//                    icon = painterResource(id = R.drawable.ic_name)
//                )
//                IconAndTextRow(
//                    modifier = Modifier,
//                    text = item.commentId.toString(),
//                    icon = painterResource(id = R.drawable.comment_id)
//                )
//            }
//        }
//    }
//}

@Composable
fun WelcomeBanner(user: CurrentUser?) {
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
    val rowModifier = if (PermissionsManager.canViewModule(Module.LocalIncidents.List)) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
    }
    val unReviewedFlagsModifier =
        if (PermissionsManager.canViewModule(Module.LocalIncidents.List)) {
            Modifier
        } else {
            Modifier.padding(horizontal = 8.dp)
        }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        CustomElevatedCard {
            Row(
                modifier = rowModifier
                    .padding(vertical = dimensionResource(R.dimen.padding_cards_content)),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                if (PermissionsManager.canViewModule(Module.LocalIncidents.List)) {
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
                        text = stringResource(id = R.string.awaiting_comments),
                        icon = R.drawable.dash_comments,
                        badge = state.statusWiseIncidents?.awaitingUserCommentCount ?: 0
                    ) {
                        onOpenIncidents("AwaitingUserComment")
                    }
                }
                if (PermissionsManager.canViewModule(Module.UnreviewedFlags.List)) {
                    SelectableButton(
                        modifier = unReviewedFlagsModifier,//.weight(1f),
                        text = stringResource(id = R.string.unreviewed_flags),
                        icon = R.drawable.dash_flags,
                        badge = state.statusWiseIncidents?.openCount ?: 0
                    ) {
                        onOpenIncidents("OPEN")
                    }
                }
            }
        }
    }
}

@Composable
private fun UnreviewedIncidentReport(
    viewModel: DashboardViewModel,
    state: DashboardState,
    onViewReportClick: () -> Unit
) {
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
                    isEnabled = PermissionsManager.canViewModule(Module.Dashboard.ViewWmrcIncidentReport)
                )

                ActionButton(
                    stringResource(id = R.string.view_reports),
                    MaterialTheme.colorScheme.primaryContainer,
                    viewModel.incidentReportSelectedUser.value != null
                ) {
                    onViewReportClick()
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
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                color = if (enabled) color else MaterialTheme.colorScheme.onSurface.copy(
                    0.3f
                )
            )
        )
    }
}

//8th
@Composable
fun LineGraph(
    modifier: Modifier = Modifier,
    listData: List<DaySeries>,
    ySteps: List<Float>,
    yRange: Float
) {
//    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    val labelPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = MaterialTheme.colorScheme.onSurface.toArgb()/*android.graphics.Color.BLACK*/
        textAlign = android.graphics.Paint.Align.RIGHT
    }
    val valuePaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = Color.Blue.toArgb()
        textAlign = android.graphics.Paint.Align.RIGHT
    }

    val cellWidth = 80.dp
    val graphHeight = 340.dp
    val yAxisLabelWidth = 40.dp
    val bottomLabelSpace = 50.dp

    val canvasWidth =
        with(LocalDensity.current) { yAxisLabelWidth + (cellWidth * listData.size/*12*/) + 1.dp }

    Box(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .height(graphHeight + bottomLabelSpace)
    ) {
        Canvas(
            modifier = Modifier
                .width(canvasWidth)
                .height(graphHeight)
        ) {
            val spacing = 30.dp.toPx()
            val graphBottom = size.height - spacing
            val graphHeightPx = graphBottom - spacing
//            val yRange = 1f

            val xStep = cellWidth.toPx()
            val xOffset = yAxisLabelWidth.toPx()
            val graphRight = xOffset + listData.size * xStep

            // Y-axis grid lines and labels
            ySteps.forEach { value ->
                val y = graphBottom - (value / yRange * graphHeightPx)

                // Grid line
                drawLine(
                    color = Color.LightGray,
                    start = Offset(xOffset, y),
                    end = Offset(graphRight, y),
                    strokeWidth = 1.dp.toPx()
                )

                // Y-axis label
                drawContext.canvas.nativeCanvas.drawText(
                    String.format("%.1f", value),
                    xOffset - 10f,
                    y + 10f,
                    labelPaint
                )
            }

            // Vertical lines between months
            for (i in 0..listData.size) {
                val x = xOffset + i * xStep
                drawLine(
                    color = Color.LightGray,
                    start = Offset(x, spacing),
                    end = Offset(x, graphBottom),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Right border line at end of December
            val rightBorderX = xOffset + listData.size * xStep - 0.5f
            drawLine(
                color = Color.LightGray,
                start = Offset(rightBorderX, spacing),
                end = Offset(rightBorderX, graphBottom),
                strokeWidth = 1.dp.toPx()
            )

            // ---- Bottom border ----
            drawLine(
                color = Color.LightGray,
                start = Offset(xOffset, graphBottom),
                end = Offset(rightBorderX, graphBottom),
                strokeWidth = 1.dp.toPx()
            )

            // ==== BAR GRAPH (processed_average) ====
            listData.forEachIndexed { index, value ->
                val avg = /*value.processedAverage?.toFloatOrNull() ?: */0f
                val barHeight = (avg / yRange) * graphHeightPx

                val left = xOffset + index * xStep + (xStep * 0.25f)
                val right = xOffset + (index + 1) * xStep - (xStep * 0.25f)
                val top = graphBottom - barHeight
                val bottom = graphBottom

                drawRect(
                    color = DeepAquaText/*.copy(alpha = 0.4f)*/,
                    topLeft = Offset(left, top),
                    size = Size(right - left, barHeight)
                )
            }

            // ==== LINE GRAPH (processed) ====
            val processedPoints = listData.mapIndexed { index, value ->
                val data = value.processed?.toFloat() ?: 0f
                val x = xOffset + (index + 0.5f) * xStep
                val y = graphBottom - (data / yRange * graphHeightPx)
                Offset(x, y)
            }

            // Connecting line
            for (i in 0 until processedPoints.size - 1) {
                drawLine(
                    color = Color.Blue,
                    start = processedPoints[i],
                    end = processedPoints[i + 1],
                    strokeWidth = 3.dp.toPx()
                )
            }

            // Dots
            processedPoints.forEachIndexed { index, point ->
                drawCircle(
                    color = Color.Red,
                    radius = 5.dp.toPx(),
                    center = point
                )
                // Show value above dot
                drawContext.canvas.nativeCanvas.drawText(
                    String.format("%.1f", listData[index].processed?.toFloat() ?: 0.0f),
                    point.x,
                    point.y - 15f,
                    valuePaint
                )
            }

            // Tilted month labels centered between lines
            val fm = labelPaint.fontMetrics
            listData.forEachIndexed { index, data ->
                val x = xOffset + (index + 0.5f) * xStep
                drawIntoCanvas { canvas ->
                    canvas.save()
                    val pivotY = size.height - 5.dp.toPx()
                    canvas.rotate(
                        degrees = -45f,
                        pivotX = x,
                        pivotY = size.height
                    )
                    canvas.nativeCanvas.drawText(
                        data.createDate ?: "",
                        x,
                        pivotY - fm.ascent, // shift baseline so nothing cuts
                        labelPaint
                    )
                    canvas.restore()
                }
            }
        }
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
                onOpenLocalIncidents = {},
                onIncidentClick = {_,_ -> },
                onViewMoreIncidentClick = {}
            )
        }
    }
}