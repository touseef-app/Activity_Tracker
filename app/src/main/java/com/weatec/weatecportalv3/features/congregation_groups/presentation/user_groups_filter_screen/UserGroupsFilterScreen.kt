package com.weatec.weatecportalv3.features.congregation_groups.presentation.user_groups_filter_screen


import android.R.attr.name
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
import com.weatec.weatecportalv3.features.contacts.data.ContactsListFilters
import com.weatec.weatecportalv3.features.congregation_groups.data.UserGroupsFilters
import com.weatec.weatecportalv3.features.contacts.presentation.contacts_filter_screen.ContactsFilterScreen
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun UserGroupsFilterScreen(
    filters: UserGroupsFilters,
    onActionClick: (UserGroupsFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val name = remember { mutableStateOf(filters.name) }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(filters.copy(name = name.value))
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
    ) {
        Column(
//            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                name.value ?: "",
                { name.value = it.ifEmpty { null } },
                label = stringResource(R.string.name) + ":",
            )

        }
    }

}


@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        ContactsFilterScreen(
            filters = ContactsListFilters(),
            onActionClick = {},
            onResetFiltersClick = {},
            onCloseClick = {})
    }
}