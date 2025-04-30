package com.example.weatec.features.incidents.presentation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ColoredLabel
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.drawer.DrawerController
import com.example.weatec.features.drawer.LocalDrawerController
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.users.presentation.UsersListScreen.UsersListViewModel
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UsersListScreen(
    viewModel: UsersListViewModel = hiltViewModel(),
    scrollState: LazyListState,
    onFilterClick: () -> Unit
) {

    val drawerController = LocalDrawerController.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(viewModel.selectedFilters.value.userName)

        NavBar(
            stringResource(
                id = R.string.users
            ),
            leftIcon = painterResource(R.drawable.hamburger),
            onLeftClick = {
                drawerController.open()
            },
            rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .padding(end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        {
                            onFilterClick()
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_filter),
                            contentDescription = null
                        )
                    }
                    IconButton(
                        {

                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
//                    OutlinedButton(
//                        "Add User",
//                        modifier = Modifier
//                            .height(35.dp)
//                            .background(MaterialTheme.colorScheme.secondaryContainer),
//                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
//                        shape = RoundedCornerShape(10.dp),
//                        style = TextStyle(
//                            fontSize = 14.sp
//                        )
//                    ) {
//
//                    }
                }
            }
        )

        LazyColumn(
//            state = scrollState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.padding(1.dp))
            }

            val users = viewModel.users.value
            items(users) { item ->
                UserInfoCard(item) {

                }
            }

            item {
                Spacer(modifier = Modifier.padding(20.dp))
            }
        }
    }
}

@Composable
fun UserInfoCard(user: User, onClick: () -> Unit) {
    CustomElevatedCard(
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
        ) {
            IconAndTextRow(
                "Jonathan",
                painterResource(R.drawable.ic_name),
                rightView = { ColoredLabel(user.type.name, user.type.color()) }
            )

            IconAndTextRow(
                "Tech Support One LLC",
                painterResource(R.drawable.ic_company)
            )

            IconAndTextRow(
                "mountainview1@weatec.com",
                painterResource(R.drawable.ic_email),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(35.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconWithText(
                    "(717)723-8903",
                    painterResource(R.drawable.ic_call)
                )
                VerticalDivider(
                    modifier = Modifier.padding(vertical = 5.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
                IconWithText(
                    "(717)723-8903",
                    painterResource(R.drawable.ic_call)
                )
            }
        }
    }
}

@Composable
fun IconAndTextRow(
    text: String,
    icon: Painter,
    rightView: (@Composable () -> Unit)? = null,
    showDivider: Boolean = true
) {
    Box(
        modifier = Modifier
            .height(35.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconWithText(
                text,
                icon
            )
            if (rightView != null) {
                rightView()
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .align(Alignment.BottomStart),
                color = LocalColors.current.horizontalDivider,
                thickness = 1.0.dp
            )
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun GreetingPreview() {
//    val drawerState = rememberDrawerState(DrawerValue.Closed)
//    val scope = rememberCoroutineScope()
//    val drawerController = remember(drawerState, scope) {
//        DrawerController(drawerState, scope)
//    }
//    WeatecTheme {
//        CompositionLocalProvider(LocalDrawerController provides drawerController) {
//            UsersListScreen(UsersListViewModel(UsersFilterViewModel())) {}
//        }
//    }
//}