package com.example.weatec.features.devices.presentation.DevicesFilterScreen

import android.R.attr.label
import android.R.attr.name
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.features.devices.data.DevicesListFilters
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.users.data.UsersListFilters
import com.example.weatec.ui.component.AppDropdown
import com.example.weatec.ui.component.AppTextField
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun DevicesFilterScreen(
    filters: DevicesListFilters,
    onActionClick: (DevicesListFilters) -> Unit,
    onCloseClick: () -> Unit
) {

    val list = listOf("asd", "asdas")

    var name by remember { mutableStateOf(filters.deviceName) }
    var source = remember { mutableStateOf(filters.deviceSource) }
    var platform = remember { mutableStateOf(filters.devicePlatform) }
    var assignment = remember { mutableStateOf(filters.deviceAssignment) }

    CustomDialog(
        primaryButtonTitle = "Search", onPrimaryClick = {
            onActionClick(DevicesListFilters(name, source.value, platform.value, assignment.value))
        }, onCloseClick = onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            AppTextField(
                name,
                { name = it },
                stringResource(R.string.device_name) + ":",
                borderColor = LocalColors.current.dialogColor,
                textStyle = TextStyle(
                    color = LocalColors.current.dialogColor
                ),
            )

            AppDropdown(
                options = list,
                selectedOption = source.value,
                onOptionSelected = { source.value = it },
                label = stringResource(R.string.device_source) + ":",
                borderColor = LocalColors.current.dialogColor,
                textStyle = TextStyle(
                    color = LocalColors.current.dialogColor
                ),
            )

            AppDropdown(
                options = list,
                selectedOption = platform.value,
                onOptionSelected = { platform.value = it },
                label = stringResource(R.string.device_platform) + ":",
                borderColor = LocalColors.current.dialogColor,
                textStyle = TextStyle(
                    color = LocalColors.current.dialogColor
                ),
            )

            AppDropdown(
                options = list,
                selectedOption = assignment.value,
                onOptionSelected = { assignment.value = it },
                label = stringResource(R.string.device_assignment) + ":",
                borderColor = LocalColors.current.dialogColor,
                textStyle = TextStyle(
                    color = LocalColors.current.dialogColor
                ),
            )

        }
    }

}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        DevicesFilterScreen(DevicesListFilters(), {}, {})
    }
}