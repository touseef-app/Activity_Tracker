package com.example.weatec.features.apps.presentation.apps_filter_screen


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.features.apps.data.AppGroupFilters
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun AppGroupsFilterScreen(
    filters: AppGroupFilters,
    onActionClick: (AppGroupFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    var groupName = remember { mutableStateOf<String?>(filters.groupName) }
    var groupID = remember { mutableStateOf<String?>(filters.groupID) }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                AppGroupFilters(
                    groupName = groupName.value,
                    groupID = groupID.value
                )
            )
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                groupID.value ?: "",
                { groupID.value = it.ifEmpty { null } },
                label = "ID:",
            )
            FormTextField(
                groupName.value ?: "",
                { groupName.value = it.ifEmpty { null } },
                label = stringResource(R.string.app_group_name) + ":",
            )

        }
    }

}


@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        AppGroupsFilterScreen(
            filters = AppGroupFilters(),
            onActionClick = {},
            onResetFiltersClick = {},
            onCloseClick = {})
    }
}