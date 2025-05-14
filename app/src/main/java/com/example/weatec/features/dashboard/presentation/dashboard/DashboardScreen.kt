package com.example.weatec.features.dashboard.presentation.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.weatec.core.presentation.SelectableButton
import com.example.weatec.core.presentation.AppDropdown
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.CustomElevatedCard
//import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.drawer.DrawerController
import com.example.weatec.features.drawer.LocalDrawerController
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppTextButton
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.presentation.SearchTextField
import com.example.weatec.features.incidents.domain.use_case.GetIncidentsUseCase
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily
import nl.qrfit.qrfit.composeViews.Loader

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onOpenIncidentsClick: () -> Unit
) {

    val statusBarHeight = getStatusBarHeight()
    val dashboardState by viewModel.dashboardState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getIncidentStatusWise()
    }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusBarHeight)
                .background(MaterialTheme.colorScheme.tertiaryContainer)
        )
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

                    SearchUserView(viewModel)

                    WelcomeBanner()

                }
            }

            LazyColumn(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item {}

                item {
                    IncidentOptions(state = dashboardState)
                }
                item {
                    UnreviewedIncidentReport(viewModel)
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
                    CommentsHeaderView()
                }

                val commentsList = viewModel.userComments.value
                items(commentsList) { item ->
                    CommentCard(item)
                }

                item {
                    Spacer(modifier = Modifier.padding(5.dp))
                }
            }
        }
    }
}

@Composable
private fun CommentsHeaderView() {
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
                onClick = { }
            )

        }

    }
}

@Composable
private fun CommentCard(text: String) {
    CustomElevatedCard {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_cards_content))
        ) {
            Text(
                text,
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(modifier = Modifier, text = "Jack", icon = painterResource(id = R.drawable.ic_name))
                IconAndTextRow(modifier = Modifier, text = "123213", icon = painterResource(id = R.drawable.comment_id))
            }
        }
    }
}

@Composable
private fun WelcomeBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Text(
            "Hello User!", modifier = Modifier.padding(16.dp), style = TextStyle(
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
private fun SearchUserView(viewModel: DashboardViewModel) {

    val drawerController = LocalDrawerController.current

    NavBar(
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
                    focusManager.clearFocus()
                    viewModel.onSearchClick()
                }
            }
        }
    )

}

@Composable
private fun IncidentOptions(state: DashboardState) {

//    when (state.statusWiseIncidentState) {
//        DataState.STATE_LOADING -> {
////            ProgressDialog()
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(165.dp), contentAlignment = Alignment.Center
//            ) {
//                Loader()
//            }
//        }
//        DataState.STATE_ERROR -> {
//            Text("Some error occur")
//        }
//        DataState.STATE_NO_DATA_FOUND -> {
//
//            Text("STATE_NO_DATA_FOUND")
//        }
//        DataState.STATE_COMPLETED -> {
//
//            CustomElevatedCard {
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(dimensionResource(R.dimen.padding_cards_content)),
//                ) {
//                    SelectableButton(
//                        modifier = Modifier.weight(1f),
//                        text = stringResource(id = R.string.waiting_wmrc),
//                        icon = R.drawable.dash_wmrc
//                    ) {
//
//                    }
//                    SelectableButton(
//                        modifier = Modifier.weight(1f),
//                        text = stringResource(id = R.string.waiting_deacon),
//                        icon = R.drawable.dash_deacon,
//                        badge = 1
//                    ) {
//
//                    }
//                    SelectableButton(
//                        modifier = Modifier.weight(1f),
//                        text = stringResource(id = R.string.waiting_admin),
//                        icon = R.drawable.dash_admin,
//                        badge = 10
//                    ) {
//
//                    }
//                    SelectableButton(
//                        modifier = Modifier.weight(1f),
//                        text = stringResource(id = R.string.unreviewed_flags),
//                        icon = R.drawable.dash_flags,
//                        badge = 10
//                    ) {
//
//                    }
//                    SelectableButton(
//                        modifier = Modifier.weight(1f),
//                        text = stringResource(id = R.string.awaiting_comments),
//                        icon = R.drawable.dash_comments,
//                        badge = 10
//                    ) {
//
//                    }
//                }
//            }
//
//        }
//    }

    CustomElevatedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.waiting_wmrc),
                icon = R.drawable.dash_wmrc,
                badge = state.statusWiseIncidents?.waitingForWMRCCount ?: 0
            ) {

            }
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.waiting_deacon),
                icon = R.drawable.dash_deacon,
                badge = state.statusWiseIncidents?.waitingForDeaconCount ?: 0
            ) {

            }
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.waiting_admin),
                icon = R.drawable.dash_admin,
                badge = state.statusWiseIncidents?.waitingForAdminCount ?: 0
            ) {

            }
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.unreviewed_flags),
                icon = R.drawable.dash_flags,
                badge = state.statusWiseIncidents?.openCount ?: 0
            ) {

            }
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.awaiting_comments),
                icon = R.drawable.dash_comments,
                badge = state.statusWiseIncidents?.awaitingUserCommentCount ?: 0
            ) {

            }
        }
    }

    /*CustomElevatedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.waiting_wmrc),
                icon = R.drawable.dash_wmrc
            ) {

            }
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.waiting_deacon),
                icon = R.drawable.dash_deacon,
                badge = 1
            ) {

            }
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.waiting_admin),
                icon = R.drawable.dash_admin,
                badge = 10
            ) {

            }
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.unreviewed_flags),
                icon = R.drawable.dash_flags,
                badge = 10
            ) {

            }
            SelectableButton(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.awaiting_comments),
                icon = R.drawable.dash_comments,
                badge = 10
            ) {

            }
        }
    }*/
}

@Composable
private fun UnreviewedIncidentReport(viewModel: DashboardViewModel) {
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
                    color = MaterialTheme.colorScheme.primary
                ), modifier = Modifier
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                AppDropdown(
                    options = viewModel.incidentReportOptions.value,
                    selectedOption = viewModel.incidentReportOption.value,
                    onOptionSelected = { viewModel.incidentReportOption.value = it },
                    placeholder = stringResource(id = R.string.select_placeholder),
                    modifier = Modifier.weight(1f),
                    height = 40.dp,
                    borderColor = MaterialTheme.colorScheme.primary,
                    backgroundColor = Color.Transparent,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    ),
                    placeholderTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    ),
                )

                ActionButton(
                    stringResource(id = R.string.view_reports),
                    MaterialTheme.colorScheme.primaryContainer,
                    !viewModel.incidentReportOption.value.isEmpty()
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
            if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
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
//            DashboardScreen(DashboardViewModel(), onOpenIncidentsClick = {})
        }
    }
}