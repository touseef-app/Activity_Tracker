package com.example.weatec.features.apps.presentation.apps_filter_screen


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.PhoneNumberVisualTransformation
import com.example.weatec.core.utils.PhoneValidator
import com.example.weatec.core.utils.ZipCodeValidator
import com.example.weatec.features.apps.data.AppsListFilters
import com.example.weatec.core.data.StateData
import com.example.weatec.features.apps.data.AppPlatform
import com.example.weatec.features.contacts.presentation.contacts_filter_screen.ContactsFilterScreen
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun AppsFilterScreen(
    viewModel: AppsFilterViewModel = hiltViewModel(),
    filters: AppsListFilters,
    onActionClick: (AppsListFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val filtersState by viewModel.filtersState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.populateFilters(filters)
    }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
        viewModel.onSave()?.let { onActionClick(it) }
    }, secondaryButtonTitle = "Reset", onSecondaryClick = {
        onResetFiltersClick()
    }, onCloseClick = onCloseClick
    ) {
        Column(
//            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                viewModel.appID.value ?: "",
                { viewModel.appID.value = it.ifEmpty { null } },
                label = "ID:",
            )
            FormTextField(
                viewModel.appName.value ?: "",
                { viewModel.appName.value = it.ifEmpty { null } },
                label = stringResource(R.string.app_name_field_title) + ":",
            )

            FormDropdown<AppPlatform>(
                options = filtersState.platformsList,
                selectedOption = viewModel.platform.value,
                onOptionSelected = { viewModel.platform.value = it },
                getLabel = { state -> state.name ?: "" },
                label = stringResource(R.string.app_platform) + ":",
                placeholder = "Select...",
                showClearButton = viewModel.platform.value != null,
                onClearDropDown = { viewModel.platform.value = null },
                validator = null,
            )

            FormTextField(
                viewModel.packageName.value ?: "",
                { viewModel.packageName.value = it.ifEmpty { null } },
                label = stringResource(R.string.app_package_name) + ":",
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    viewModel.otherDeviceCategoryName.value ?: "",
                    { viewModel.otherDeviceCategoryName.value = it.ifEmpty { null } },
                    label = stringResource(R.string.other_device_category_name) + ":",
                    modifier = Modifier.weight(1f),
                )

                FormTextField(
                    viewModel.otherDeviceScoreLevel.value ?: "",
                    { viewModel.otherDeviceScoreLevel.value = it.ifEmpty { null } },
                    label = stringResource(R.string.other_device_score_level) + ":",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    viewModel.phoneCategoryName.value ?: "",
                    { viewModel.phoneCategoryName.value = it.ifEmpty { null } },
                    label = stringResource(R.string.phone_category_name) + ":",
                    modifier = Modifier.weight(1f),
                )

                FormTextField(
                    viewModel.phoneScoreLevel.value ?: "",
                    { viewModel.phoneScoreLevel.value = it.ifEmpty { null } },
                    label = stringResource(R.string.phone_score_level) + ":",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

}


@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        AppsFilterScreen(
            filters = AppsListFilters(),
            onActionClick = {},
            onResetFiltersClick = {},
            onCloseClick = {})
    }
}