package com.weatec.weatecportalv3.features.congregation_groups.presentation.user_group_details.user_group_filters

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.IntValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.ZipCodeValidator
import com.weatec.weatecportalv3.features.apps.presentation.app_groups.add_app_group_dialog.AddAppGroupViewModel
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupDetailsUsersFilters
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest
import kotlin.text.ifEmpty

@Composable
fun GroupDetailsUsersFiltersScreen(
    filters: GroupDetailsUsersFilters,
    wmrcGroups: List<WmrcGroupData>,
    onActionClick: (GroupDetailsUsersFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val userId = remember { mutableStateOf<String?>(filters.userId) }
    val name = remember { mutableStateOf<String?>(filters.name) }
    val email = remember { mutableStateOf<String?>(filters.email) }
    val phone = remember { mutableStateOf<String?>(filters.phone) }
    val company = remember { mutableStateOf<String?>(filters.company) }
    val wmrcGroup = remember { mutableStateOf<String?>(filters.wmrcGroup ?: "All") }

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        CustomDialog(
            dialogTitle = "Search & Filter Users",
            primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
                onActionClick(filters.copy(
                    userId = userId.value,
                    name = name.value,
                    email = email.value,
                    phone = phone.value,
                    company = company.value,
                    wmrcGroup = if (wmrcGroup.value == "All") null else wmrcGroup.value
                ))
            }, secondaryButtonTitle = "Reset", onSecondaryClick = {
                onResetFiltersClick()
            }, onCloseClick = onCloseClick
        ) {
            Column(
//            modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    FormTextField(
                        userId.value ?: "",
                        { userId.value = it.ifEmpty { null } },
                        label = stringResource(R.string.user_id) + ":",
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number,
                        validator = IntValidator("User Id"),
                    )
                    FormTextField(
                        name.value ?: "",
                        { name.value = it.ifEmpty { null } },
                        label = stringResource(R.string.name) + ":",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    FormTextField(
                        email.value ?: "",
                        { email.value = it.ifEmpty { null } },
                        label = stringResource(R.string.email) + ":",
                        modifier = Modifier.weight(1f)
                    )
                    FormTextField(
                        company.value ?: "",
                        { company.value = it.ifEmpty { null } },
                        label = stringResource(R.string.company) + ":",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    FormTextField(
                        phone.value ?: "",
                        { phone.value = it.ifEmpty { null } },
                        label = stringResource(R.string.phone) + ":",
                        modifier = Modifier.weight(1f),
//                        validator = ZipCodeValidator(),
                        keyboardType = KeyboardType.Number
                    )

                    FormDropdown(
                        modifier = Modifier.weight(1f),
                        options = listOf("All") + wmrcGroups.map { it.type ?: "" },
                        selectedOption = wmrcGroup.value,
                        onOptionSelected = { wmrcGroup.value = it },
                        getLabel = { it },
                        label = stringResource(R.string.wmrc_group) + ":",
                        placeholder = "Select...",
                        showClearButton = wmrcGroup.value != null,
                        onClearDropDown = { wmrcGroup.value = null },
                        validator = null,
                    )
                }

            }
        }
    }
}
//fun GroupDetailsUsersFiltersScreen(
//    filters: GroupDetailsUsersFilters,
//    onActionClick: (GroupDetailsUsersFilters) -> Unit,
//    onResetFiltersClick: () -> Unit,
//    onCloseClick: () -> Unit
//) {
//
//    val name = remember { mutableStateOf(filters.name) }
//
//    CustomDialog(
//        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
//            onActionClick(filters.copy(name = name.value))
//        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
//            onResetFiltersClick()
//        }, onCloseClick = onCloseClick
//    ) {
//        Column(
////            modifier = Modifier.verticalScroll(rememberScrollState()),
//            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
//        ) {
//
//            FormTextField(
//                name.value ?: "",
//                { name.value = it.ifEmpty { null } },
//                label = stringResource(R.string.name) + ":",
//            )
//
//        }
//    }
//
//}