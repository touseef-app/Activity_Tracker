package com.example.weatec.features.dashboard.presentation.dashboard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.weatec.ui.component.AppDropdown
import com.example.weatec.ui.component.AppTextField
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.drawer.DrawerController
import com.example.weatec.features.drawer.LocalDrawerController
import com.example.weatec.ui.component.AppFilledButton
import com.example.weatec.ui.component.AppTextButton
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onOpenIncidentsClick: () -> Unit
) {

    val statusBarHeight = getStatusBarHeight()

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
                item {
                    Spacer(modifier = Modifier.padding(0.dp))
                }
                item {
                    IncidentOptions()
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
                    Spacer(modifier = Modifier.padding(dimensionResource(R.dimen.padding_between_content)))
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
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconWithText("Jack", painterResource(id = R.drawable.ic_name))
                IconWithText("123213", painterResource(id = R.drawable.comment_id))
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

                AppTextField(
                    viewModel.userSearchQuery.value,
                    { viewModel.userSearchQuery.value = it },
                    placeholder = stringResource(id = R.string.search_user),
                    modifier = Modifier.weight(1f),
                    height = 40.dp,
                    borderColor = Color.White,
                    backgroundColor = Color.Transparent,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 12.sp
                    ),
                    placeholderTextStyle = TextStyle(
                        color = Color.White,
                        fontSize = 12.sp
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.dash_ic_search),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .padding(start = 10.dp)
                        )
                    }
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
private fun IncidentOptions() {

    ElevatedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
//                .padding(top = 8.dp)
            ,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ButtonWithBadge(stringResource(id = R.string.waiting_wmrc), R.drawable.dash_wmrc) {

            }
            ButtonWithBadge(
                stringResource(id = R.string.waiting_deacon), R.drawable.dash_deacon, badge = 1
            ) {

            }
            ButtonWithBadge(
                stringResource(id = R.string.waiting_admin), R.drawable.dash_admin, badge = 10
            ) {

            }
            ButtonWithBadge(
                stringResource(id = R.string.unreviewed_flags), R.drawable.dash_flags, badge = 10
            ) {

            }
            ButtonWithBadge(
                stringResource(id = R.string.awaiting_comments),
                R.drawable.dash_comments,
                badge = 10
            ) {

            }
        }
    }
}

@Composable
private fun ButtonWithBadge(
    text: String, @DrawableRes icon: Int, badge: Int = 0, onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(8.dp)
            .clickable(onClick = onClick)
    ) {
        BadgedBox(
            badge = {
                if (badge > 0) {
                    Badge(
                        containerColor = Color.Red, contentColor = Color.White
                    ) {
                        Text("$badge")
                    }
                }
            }) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text, textAlign = TextAlign.Center, style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 8.sp,
                        textAlign = TextAlign.Center,
                    )
                )
            }
        }
    }
}

@Composable
private fun UnreviewedIncidentReport(viewModel: DashboardViewModel) {
    ElevatedCard(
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
            DashboardScreen(DashboardViewModel(), onOpenIncidentsClick = {})
        }
    }
}