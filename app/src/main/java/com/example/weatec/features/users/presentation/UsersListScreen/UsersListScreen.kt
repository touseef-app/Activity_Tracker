package com.example.weatec.features.users.presentation.UsersListScreen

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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.dimensionResource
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
import com.example.weatec.features.users.presentation.component.IconAndTextRow
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UsersListScreen(
    viewModel: UsersListViewModel = hiltViewModel(),
    onFilterClick: () -> Unit,
    onAddClick: () -> Unit,
    onUserClick: (User) -> Unit
) {

    val drawerController = LocalDrawerController.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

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
                        .height(40.dp),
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
                            onAddClick()
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }

            val users = viewModel.users.value
            items(users) { item ->
                UserInfoCard(item) {
                    onUserClick(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(dimensionResource(R.dimen.padding_between_content)))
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
                .padding(
                    vertical = 2.dp,
                    horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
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
            UsersListScreen(onFilterClick = {}, onAddClick = {}, onUserClick = {})
        }
    }
}