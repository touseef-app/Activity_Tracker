package com.weatec.weatecportalv3.features.devices.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceInfoCard(
    modifier: Modifier = Modifier,
    isAddingDeviceToUser: Boolean = false,
    device: Device,
    rightView: (@Composable () -> Unit)? = null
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
                text = device.name ?: "", icon = null, rightView = rightView,
                border = SideBorder.BOTTOM
            )

            FlowRow(
                maxItemsInEachRow = 2,
            ) {
                device.subscription?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_subscription),
                    )
                }
                device.deviceTx?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_code),
                    )
                }

                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.status,
                    icon = painterResource(R.drawable.ic_device_online),
                )
                device.deviceTypeName?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_type),
                    )
                }
                device.platform?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_platform),
                    )
                }
                device.source?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_organization),
                    )
                }
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.activeState,
                    icon = painterResource(R.drawable.ic_device_state),
                )
                device.notes?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_notes),
                    )
                }
                if (isAddingDeviceToUser) {

                    device.email?.let {
                        IconAndTextRow(
                            modifier = Modifier.weight(1f),
                            text = it,
                            icon = painterResource(R.drawable.ic_email),
                        )
                    }
                }
            }
            if (isAddingDeviceToUser) {
                FlowRow(
                    modifier = Modifier.padding(bottom = 6.dp),
                    maxItemsInEachRow = 2,
                ) {
                    device.createdDate?.let {
                        HeadingWithText(
                            modifier = Modifier.weight(1f),
                            headingText = stringResource(R.string.create_date),
                            text = it,
                        )
                    }
                    device.lastUsageDate?.let {
                        HeadingWithText(
                            modifier = Modifier.weight(1f),
                            headingText = stringResource(R.string.last_traffic_date),
                            text = it,
                        )
                    }
                }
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