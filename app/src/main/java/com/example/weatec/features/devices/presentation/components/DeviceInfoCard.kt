package com.example.weatec.features.devices.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.features.devices.data.Device
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.utils.SideBorder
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
                text = device.name ?:"", icon = null, rightView = rightView,
                border = SideBorder.BOTTOM
            )

            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.subscription ?:"",
                    icon = painterResource(R.drawable.ic_device_subscription),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.deviceId.toString(),
                    icon = painterResource(R.drawable.ic_device_code),
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.status,
                    icon = painterResource(R.drawable.ic_device_online),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.deviceTypeName ?:"",
                    icon = painterResource(R.drawable.ic_device_type),
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.platform ?:"",
                    icon = painterResource(R.drawable.ic_device_platform),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.source ?:"",
                    icon = painterResource(R.drawable.ic_device_organization),
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.activeState ?:"",
                    icon = painterResource(R.drawable.ic_device_state),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.notes ?:"",
                    icon = painterResource(R.drawable.ic_device_notes),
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
                device = Device(name = "asdasd\nsdsdfreferf\nreferf", _status = "Online"),
                rightView = {
                    IconButton(
                        onClick = {},
                        modifier = Modifier.size(24.dp),
                        content = {
                            Image(
                                painterResource(R.drawable.ic_trash),
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(20.dp),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                            )
                        }
                    )
                }
            )

            DeviceInfoCard(device = Device(name = "", _status = "Online"))
        }
    }
}