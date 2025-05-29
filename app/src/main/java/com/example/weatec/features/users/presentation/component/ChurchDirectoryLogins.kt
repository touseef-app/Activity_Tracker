package com.example.weatec.features.users.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.features.users.data.ChurchDirectoryLogin
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun ChurchDirectoryLogins(devices: List<ChurchDirectoryLogin>) {

    var showDialog by remember { mutableStateOf(false) }
    var objectToDelete by remember { mutableStateOf<ChurchDirectoryLogin?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
    ) {
        item {}

        val users = devices
        items(users) { item ->
            ChurchDirectoryLoginCard(
                info = item,
                rightView = {
                    Image(
                        painterResource(R.drawable.ic_trash),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .clickable(onClick = {
                                objectToDelete = item
                                showDialog = true
                            }),
                    )
                })
        }

        item {}
    }


    // Dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(text = "Delete Alert") },
            text = { Text("Are you sure you want to remove this?") },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

}


@Composable
private fun ChurchDirectoryLoginCard(
    modifier: Modifier = Modifier,
    info: ChurchDirectoryLogin,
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
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_cards_content))
        ) {
            IconAndTextRow(
                text = info.deviceName, icon = null, rightView = rightView,
                border = SideBorder.BOTTOM,
                textStyle = TextStyle(
                    fontSize = 14.sp
                )
            )

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "First Use Date",
                    text = info.firstUseDate,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Last Authenticated Date",
                    text = info.lastAuthDate,
                )
            }

            HeadingWithText(
                modifier = Modifier,
                headingText = "Token Expiry Date",
                text = info.lastAuthDate,
            )

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))

        }
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        ChurchDirectoryLogins(
            listOf(
                ChurchDirectoryLogin(
                    deviceName = "asdwqd2ewdqweqdw",
                    firstUseDate = "06-20-2023 4:18 AM",
                    lastAuthDate = "06-20-2023 4:18 AM",
                    tokenExpiryDate = "06-20-2023 4:18 AM"
                ),
                ChurchDirectoryLogin(
                    deviceName = "asdwqd2ewdqweqdw",
                    firstUseDate = "06-20-2023 4:18 AM",
                    lastAuthDate = "06-20-2023 4:18 AM",
                    tokenExpiryDate = "06-20-2023 4:18 AM"
                )
            )
        )
    }
}