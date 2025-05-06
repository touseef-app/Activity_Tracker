package com.example.weatec.features.usage_record.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.ui.component.AppTextField
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.features.users.data.UsersListFilters
import com.example.weatec.ui.component.AppDropdown
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UsageRecordFilterScreen(filters: UsageRecordListFilters, onActionClick: (UsageRecordListFilters) -> Unit, onCloseClick: () -> Unit) {

    var pageTitle by remember { mutableStateOf(filters.pageTitle) }
    var scoreFrom by remember { mutableStateOf(filters.scoreFrom) }
    var to by remember { mutableStateOf(filters.to) }
    var appName by remember { mutableStateOf(filters.appName) }
    var url by remember { mutableStateOf(filters.url) }
    var selectedUserName = remember { mutableStateOf(filters.userName) }
    var selectedDeviceName = remember { mutableStateOf(filters.deviceName) }
    var selectedSource = remember { mutableStateOf(filters.source) }
    var selectedType = remember { mutableStateOf(filters.type) }
    var startDate by remember { mutableStateOf(filters.startDate) }
    var endDate by remember { mutableStateOf(filters.endDate) }

//    var selectedUserType = remember { mutableStateOf(filters.selectedUserType) }
    val userTypes = UserType.entries.map { it.name }


    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search),
        onPrimaryClick =  {
//            onActionClick(UsersListFilters(userName, companyName, selectedUserType.value))
        },
        onCloseClick =  onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            AppTextField(
                value = pageTitle,
                onValueChange = { pageTitle = it },
                label = stringResource(R.string.page_title),
                borderColor = LocalColors.current.dialogColor,
                textStyle = TextStyle(
                    color = LocalColors.current.dialogColor
                ),
                height = dimensionResource(R.dimen.form_text_field_size),
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppTextField(
                    modifier = Modifier.weight(1f),
                    value = scoreFrom,
                    onValueChange = { scoreFrom = it },
                    label = stringResource(R.string.score_from),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size),
                )
                AppTextField(
                    modifier = Modifier.weight(1f),
                    value = to,
                    onValueChange = { to = it },
                    label = stringResource(R.string.to),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size),
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppTextField(
                    modifier = Modifier.weight(1f),
                    value = appName,
                    onValueChange = { appName = it },
                    label = stringResource(R.string.app_name_field_title),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size),
                )
                AppTextField(
                    modifier = Modifier.weight(1f),
                    value = url,
                    onValueChange = { url = it },
                    label = stringResource(R.string.url),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size),
                )
            }



            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = selectedUserName.value,
                    onOptionSelected = { selectedUserName.value = it },
                    label = stringResource(R.string.username),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size)
                )
                AppDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = selectedDeviceName.value,
                    onOptionSelected = { selectedDeviceName.value = it },
                    label = stringResource(R.string.username),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size)
                )
            }


            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = selectedSource.value,
                    onOptionSelected = { selectedSource.value = it },
                    label = stringResource(R.string.source),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size)
                )
                AppDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = selectedType.value,
                    onOptionSelected = { selectedType.value = it },
                    label = stringResource(R.string.type),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size)
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppTextField(
                    modifier = Modifier.weight(1f),
                    value = startDate,
                    readOnly = true,
                    onValueChange = { startDate = it },
                    label = stringResource(R.string.start_date),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size),
                    trailingIcon = {
                        IconButton(onClick = {}) {
                            Icon(
                                painterResource(R.drawable.ic_calender),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                )
                AppTextField(
                    modifier = Modifier.weight(1f),
                    value = endDate,
                    readOnly = true,
                    onValueChange = { url = it },
                    label = stringResource(R.string.end_date),
                    borderColor = LocalColors.current.dialogColor,
                    textStyle = TextStyle(
                        color = LocalColors.current.dialogColor
                    ),
                    height = dimensionResource(R.dimen.form_text_field_size),
                    trailingIcon = {
                        IconButton(onClick = {}) {
                            Icon(
                                painterResource(R.drawable.ic_calender),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                )
            }

        }
    }

}

@Preview(showBackground = true)
@Composable
private fun UsageRecordFilterScreenPreview() {
    WeatecTheme {
        UsageRecordFilterScreen(UsageRecordListFilters(), {}, {})
    }
}