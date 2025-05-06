package com.example.weatec.features.devices.presentation.components

import android.R.attr.onClick
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.users.presentation.component.IconAndTextRow

@Composable
fun DeviceInfoCard(modifier:Modifier = Modifier, device: Device, rightView: (@Composable () -> Unit)? = null) {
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
                text = "MEM-CARL-PC", icon = null, rightView = rightView
            )

            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "CB Burkholder Inc",
                    icon = painterResource(R.drawable.ic_device_subscription),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "24245",
                    icon = painterResource(R.drawable.ic_device_code),
                    showDivider = false
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "yes",
                    icon = painterResource(R.drawable.ic_device_online),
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
                    text = "Windows",
                    icon = painterResource(R.drawable.ic_device_platform),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "Ever Accountable",
                    icon = painterResource(R.drawable.ic_device_organization),
                    showDivider = false
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "Active",
                    icon = painterResource(R.drawable.ic_device_state),
                    showDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "Device Notes",
                    icon = painterResource(R.drawable.ic_device_notes),
                    showDivider = false
                )
            }

        }
    }
}