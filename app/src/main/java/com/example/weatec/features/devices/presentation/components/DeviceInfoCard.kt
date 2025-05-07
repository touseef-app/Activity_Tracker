package com.example.weatec.features.devices.presentation.components

import android.R.attr.onClick
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.presentation.DevicesList.DevicesListViewModel
import com.example.weatec.features.devices.presentation.UserDevices.UserDevicesList
import com.example.weatec.features.users.presentation.component.IconAndTextRow
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun DeviceInfoCard(
    modifier: Modifier = Modifier, device: Device, rightView: (@Composable () -> Unit)? = null
) {
    CustomElevatedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            IconAndTextRow(
                text = device.name, icon = null, rightView = rightView
            )

            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.subscription,
                    icon = painterResource(R.drawable.ic_device_subscription),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.deviceId,
                    icon = painterResource(R.drawable.ic_device_code),
                    showDivider = false
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.status,
                    icon = painterResource(R.drawable.ic_device_online),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.type,
                    icon = painterResource(R.drawable.ic_device_type),
                    showDivider = false
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.platform,
                    icon = painterResource(R.drawable.ic_device_platform),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.source,
                    icon = painterResource(R.drawable.ic_device_organization),
                    showDivider = false
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.activeState,
                    icon = painterResource(R.drawable.ic_device_state),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.notes,
                    icon = painterResource(R.drawable.ic_device_notes),
                    showDivider = false
                )
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            DeviceInfoCard(
                device = Device(name = "asdasd\nsdsdfreferf\nreferf", status = "Online"),
                rightView = {
                    Image(
                        painterResource(R.drawable.ic_trash),
                        contentDescription = null,
                        modifier = Modifier
                            .clickable(onClick = {}),
                    )
                }
            )

            DeviceInfoCard(device = Device(name = "", status = "Online"))
        }
    }
}