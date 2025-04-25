package com.example.weatec.features.dashboard.presentation.dashboard

import android.R.attr.text
import android.R.attr.top
import android.R.id
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.weatec.LocalRootNavController
//import com.example.weatec.LocalRootNavController
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomTextField
import com.example.weatec.core.presentation.DropdownOptionPicker
import com.example.weatec.core.presentation.FilledButton
import com.example.weatec.navigation.tabs.LocalIncidents
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily


@Composable
private fun getStatusBarHeight(): Dp {
    return WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
}

@Composable
fun DashboardScreen(viewModel: DashboardViewModel = hiltViewModel()) {

    val rootNavController = LocalRootNavController.current
    val statusBarHeight = getStatusBarHeight()

    Box {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusBarHeight)
                .offset(y = (-statusBarHeight))
                .background(MaterialTheme.colorScheme.tertiaryContainer)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    SearchUserView(viewModel)

                    WelcomeBanner()

                }
            }

            LazyColumn(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    IncidentOptions()
                }
                item {
                    UnreviewedIncidentReport()
                }

                item {
                    FilledButton(
                        stringResource(id = R.string.open_incidents), Modifier.fillMaxWidth()
                    ) {
                        rootNavController.navigate(LocalIncidents.route)
                    }
                }

                item {
                    CommentsHeaderView()
                }

                items(5) { index ->
                    CommentCard()
                }

                item {
                    Box(modifier = Modifier.padding(20.dp))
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
                )
            )
            TextButton({

            }) {
                Text(
                    stringResource(id = R.string.view_more), style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = LocalColors.current.tabItem
                    )
                )
            }
        }

    }
}

@Composable
private fun CommentCard() {
    ElevatedCard {
        Column(
            modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Combined 12 incidents into one. Incident numbers 469654, 469676, 469677, 469713, 470955, 476957, 494882, 496318, 500196, 501722, 505723, were added to 335885",
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 14.sp,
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
private fun IconWithText(text: String, icon: Painter) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = "Drawer",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .width(15.dp)
                .height(15.dp)

        )
        Text(
            text, style = TextStyle(
                fontFamily = primaryFontFamily,
                fontSize = 12.sp,
            )
        )
    }
}

@Composable
private fun WelcomeBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Text(
            "Hello User!", modifier = Modifier.padding(16.dp), style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
        )
    }
}

@Composable
private fun SearchUserView(viewModel: DashboardViewModel) {

    val context = LocalContext.current
    val rootNavController = LocalRootNavController.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            painter = painterResource(id = R.drawable.hamburger),
            contentDescription = "Drawer",
            tint = Color.White,
            modifier = Modifier
                .width(30.dp)
                .height(30.dp)
                .clickable(onClick = {
                    rootNavController.popBackStack()
                })
        )

        val focusManager = LocalFocusManager.current

        CustomTextField(
            viewModel.userSearchQuery.value,
            { viewModel.userSearchQuery.value = it },
            { focusManager.clearFocus() },
            placeholder = stringResource(id = R.string.search_user),
            modifier = Modifier.weight(1f),
            leadingIcon = painterResource(id = R.drawable.dash_ic_search)
        )

        ActionButton(
            "Search",
        ) {
            focusManager.clearFocus()
        }

    }

}

@Composable
private fun IncidentOptions() {
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .border(
//                0.25.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(12.dp)
//            )
//            .clip(RoundedCornerShape(12.dp))
//            .background(MaterialTheme.colorScheme.surface),
//    )
    ElevatedCard() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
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
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                    )
                )
            }
        }
    }
}

@Composable
private fun UnreviewedIncidentReport() {
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .border(
//                0.25.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(12.dp)
//            )
//            .clip(RoundedCornerShape(12.dp))
//            .background(MaterialTheme.colorScheme.tertiary),
//    )
    ElevatedCard(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Text(
            stringResource(id = R.string.unreviewed_incident_reports), style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            ), modifier = Modifier
                .padding(horizontal = 10.dp)
                .padding(top = 10.dp)
        )
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            var selected by remember { mutableStateOf("") }

            DropdownOptionPicker(
                options = listOf(
                    "Option 1",
                    "Option 2",
                    "Option 3",
                    "Option 1",
                    "Option 2",
                    "Option 3",
                    "Option 1",
                    "Option 2",
                    "Option 3",
                    "Option 1",
                    "Option 2",
                    "Option 3",
                    "Option 1",
                    "Option 2",
                    "Option 3"
                ),
                selectedOption = selected,
                onOptionSelected = { selected = it },
                modifier = Modifier.weight(1f)
            )

            ActionButton(
                stringResource(id = R.string.view_reports),
                MaterialTheme.colorScheme.primaryContainer
            ) {

            }
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    fillColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick,
        modifier = Modifier.height(30.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = fillColor
        ),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary),
    ) {
        Text(
            text, style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
            )
        )
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        DashboardScreen(DashboardViewModel())
    }
}