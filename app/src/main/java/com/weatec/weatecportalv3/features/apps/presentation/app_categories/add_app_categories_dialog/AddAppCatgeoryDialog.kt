package com.weatec.weatecportalv3.features.apps.presentation.app_categories.add_app_categories_dialog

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.apps.presentation.app_categories.CategoriesCommonDataViewModel
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AddAppCategoryDialog(
    isUpdating: Boolean = false,
    viewModel: AddAppCategoryViewModel = hiltViewModel(),
    commonDataViewModel: CategoriesCommonDataViewModel,
    onBackClick: () -> Unit = {},
    onCreate: () -> Unit = {},
    onUpdate: () -> Unit = {},
) {

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val validateForm = remember { mutableStateOf(false) }

    val filtersState by commonDataViewModel.filtersState.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (isUpdating && filtersState.levelsList.isNotEmpty()){
            viewModel.populate(filtersState.levelsList)
        }
    }

    LaunchedEffect(filtersState) {
        if (viewModel.categoryLevel.value == null && isUpdating){
            viewModel.populate(filtersState.levelsList)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                    onCreate()
                }


                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    onUpdate()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .padding(
                top = paddingTop,
                bottom = paddingBottom.times(2.0f) + paddingTop
            ), shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(40.dp))

                Text(
                    stringResource(if (isUpdating) R.string.edit_category else R.string.create_an_app_category),
                    modifier = Modifier,
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                IconButton(
                    onBackClick,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_cross),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            FormTextField(
                viewModel.categoryName.value,
                { viewModel.categoryName.value = it },
                label = stringResource(R.string.name) + ":",
                validator = NotEmptyValidator("Name"),
                isFormSubmit = validateForm.value
            )

            FormDropdown<String>(
                options = filtersState.typesList,
                selectedOption = viewModel.categoryType.value,
                onOptionSelected = { viewModel.categoryType.value = it },
                getLabel = { state -> state },
                label = stringResource(R.string.type) + ":",
                placeholder = "Select...",
                validator = DropDownValidator("Type"),
                isFormSubmit = validateForm.value
            )

            FormDropdown<RefCategoryLevel>(
                options = filtersState.levelsList,
                selectedOption = viewModel.categoryLevel.value,
                onOptionSelected = { viewModel.categoryLevel.value = it },
                getLabel = { state -> "${state.categoryLevelCD} : (${state.pointNr} points)" },
                label = stringResource(R.string.status) + ":",
                placeholder = "Select...",
                validator = DropDownValidator("Level"),
                isFormSubmit = validateForm.value
            )

            if (!isUpdating || PermissionsManager.canViewModule(Module.AppCategory.Update)) {
                TonalButton(
                    text = if (isUpdating) "Save" else "Create", icon = {
                        if (viewModel.showLoader.value) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp), color = Color.White
                            )
                        }
                    }, iconAlignment = Alignment.CenterEnd
                ) {
                    if (!viewModel.showLoader.value) {
                        validateForm.value = true
                        if (isUpdating) {
                            viewModel.updateAppCategory()
                        } else {
                            viewModel.createNewAppCategory()
                        }
                    }
                }
            }
        }
    }
}