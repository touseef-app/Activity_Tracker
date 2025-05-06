package com.example.weatec.features.devices.presentation.DevicesList

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DrawerValue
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.ColorType
import com.example.weatec.core.presentation.ColoredLabel
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.drawer.DrawerController
import com.example.weatec.features.drawer.LocalDrawerController
import com.example.weatec.features.users.presentation.UsersListScreen.UsersListViewModel
import com.example.weatec.features.users.presentation.component.IconAndTextRow
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun DevicesListScreen(
    viewModel: DevicesListViewModel = hiltViewModel(),
    onFilterClick: () -> Unit,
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
                id = R.string.users_devices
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
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            val users = viewModel.devices.value
            items(users) { item ->
                DeviceInfoCard(item) {
//                    onUserClick(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(dimensionResource(R.dimen.padding_between_content)))
            }
        }

    }
}

@Composable
private fun DeviceInfoCard(device: Device, onClick: () -> Unit) {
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
                text = "ernest_martin",
                icon = null,
                rightView = { ColoredLabel(device.status, if (device.status == "Online") ColorType.Green else ColorType.Orange) }
            )

            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "Ernest G. Martion",
                    icon = painterResource(R.drawable.ic_device_subscription),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "9.2.3.0",
                    icon = painterResource(R.drawable.ic_device_version),
                    showDivider = false
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "Windows",
                    icon = painterResource(R.drawable.ic_device_platform),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "Phone",
                    icon = painterResource(R.drawable.ic_device_type),
                    showDivider = false
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "Ever Accountable",
                    icon = painterResource(R.drawable.ic_device_organization),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "martincenter@emypeople.net",
                    icon = painterResource(R.drawable.ic_email),
                    showDivider = false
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
            DevicesListScreen(DevicesListViewModel(), onFilterClick = {})
        }
    }
}