package com.weatec.weatecportalv3.features.apps.presentation.check_apps


import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import kotlinx.coroutines.launch

@Composable
fun CheckAppsScreen(
    viewModel: CheckAppsViewModel = hiltViewModel(),
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val viewState by viewModel.checkAppsState.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            index?.let {
                if ((index - 4) == viewState.appsList.lastIndex) {
                    viewModel.loadNextPage()
                }
            }
        }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.appsListState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }

                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(
                stringResource(id = R.string.check_apps),
                leftIcon = painterResource(R.drawable.hamburger),
                onLeftClick = {
                    drawerController.open()
                })
        },
        content = { paddingValues ->

            Column(
                Modifier
                    .padding(paddingValues)
                    .padding(dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {
                        FormTextField(
                            viewModel.keyWord.value,
                            onValueChange = {
                                /*val filtered = it.filterIndexed { index, c ->
                                    c.isDigit()
                                }*/
                                viewModel.keyWord.value = it
                            },
                            label = stringResource(R.string.enter_app_name_keyword) + " *",
                            validator = NotEmptyValidator(fieldName = stringResource(R.string.enter_app_name_keyword)),
                            isFormSubmit = viewModel.validateForm.value
                        )
                    }

                    item {
                        FormDropdown<DropdownItem>(
                            options = viewState.platforms,
                            selectedOption = viewModel.platform.value,
                            onOptionSelected = { viewModel.platform.value = it },
                            getLabel = { state -> state.label },
                            label = stringResource(R.string.app_platform) + " *",
                            placeholder = "Select...",
                            showClearButton = viewModel.platform.value != null,
                            onClearDropDown = { viewModel.platform.value = null },
                            validator = DropDownValidator(stringResource(R.string.app_platform)),
                            isFormSubmit = viewModel.validateForm.value,
                            isLoading = viewState.platformsState == DataState.Loading
                        )

                    }

                    item {
                        AppFilledButton(
                            text = stringResource(R.string.search),
                            modifier = Modifier
                        ) {
                            viewModel.validateForm()
                        }
                    }

                    item {
                        AnimatedVisibility(
                            visible = (!viewModel.showLoader.value && viewState.appsList.isEmpty() && viewState.appsListState != DataState.Idle),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            NoContentView(
                                "No Apps found",
                                icon = painterResource(R.drawable.tab_incident),
                            )
                        }
                    }

                    items(viewState.appsList) { item ->
                        AppCard(item, viewModel)
                    }

                    if (viewModel.showLoader.value && viewState.appsList.isNotEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                                contentAlignment = Alignment.Center
                            ) {
                                Loader()
                            }
                        }
                    } else {
                        item {}
                    }

                }

            }
        }
    )


    if (viewModel.showLoader.value && viewState.appsList.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

}

@Composable
fun AppCard(app: App, viewModel: CheckAppsViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    CustomElevatedCard(
        onClick = {
            scope.launch {
                if (app.appPackageName != null && ((app.appPlatform?.contains("google", true) == true) || (app.appPlatform?.contains(
                        "iOS", true
                    ) == true))
                ) {
                    val urlToOpen = if (app.appPlatform.contains("google")) {
                        "https://play.google.com/store/apps/details?id=${app.appPackageName}"
                    } else {
                        viewModel.getTrackViewUrl(
                            app.id ?: 0,
                            app.appPackageName,
                            app.appPlatform
                        )
                    }
                    if (urlToOpen != null && urlToOpen.isNotEmpty()) {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            urlToOpen.toUri()
                        )
                        context.startActivity(intent)
                    } else {
                        AppToast.makeText(
                            context,
                            "Sorry, no App Store information available.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    AppToast.makeText(
                        context,
                        "Sorry, no App Store information available.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.platform),
                    text = app.appPlatform ?: "",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.app_name_field_title),
                    text = app.appName ?: "",
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.app_package_name),
                    text = app.appPackageName ?: "",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.type_phone_other_device),
                    text = "${app.categorization?.phone?.appTypeName} | ${app.categorization?.otherDevice?.appTypeName}"
                )

            }

        }
    }
}