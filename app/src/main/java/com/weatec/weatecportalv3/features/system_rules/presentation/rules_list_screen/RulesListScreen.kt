package com.weatec.weatecportalv3.features.system_rules.presentation.rules_list_screen

import android.content.Context
import android.net.Uri
import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import kotlinx.coroutines.flow.collectLatest

@Composable
fun RulesListScreen(
    viewModel: RulesListViewModel = hiltViewModel(),
    onFilterClick: () -> Unit,
    onAddClick: () -> Unit,
    onCheckRulesClick: () -> Unit,
    onRuleClick: (Rule) -> Unit
) {
    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val createFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.saveExportedCsv(context, uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.exportRequest.collect {
            createFileLauncher.launch("rules.csv")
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
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.listData.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    if (viewModel.showLoader.value && viewModel.listData.value.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    AnimatedVisibility(
        visible = (!viewModel.showLoader.value && viewModel.listData.value.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "No Rules found",
            icon = painterResource(R.drawable.drawer_contacts),
            actionTitle = "Reset Filters",
            onRetry = {
                viewModel.presetFilters()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.system_rules
            ),
            leftIcon = painterResource(R.drawable.hamburger),
            onLeftClick = {
                drawerController.open()
            },
            rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    val badge = viewModel.selectedFilters.value.appliedFiltersCount()
                    BadgedBox(
                        badge = {
                            if (badge > 0) {
                                Badge(
                                    containerColor = Color.Red, contentColor = Color.White
                                ) {
                                    Text("$badge")
                                }
                            }
                        }) {
                        IconButton(
                            {
                                onFilterClick()
                            }, modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_filter), contentDescription = null
                            )
                        }
                    }
                    if (PermissionsManager.canViewModule(Module.Rules.ExportRules)) {
                        Image(
                            painterResource(R.drawable.ic_export),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .size(30.dp)
                                .clickable(onClick = {
                                    viewModel.requestExport()
                                }),
                        )
                    }
                    if (PermissionsManager.canViewModule(Module.Rules.Store)) {
                        IconButton(
                            {
                                onAddClick()
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_add),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }
            item {
                AppOutlinedFilledButton(Modifier.fillMaxWidth(), text = stringResource(R.string.check_rules)) {
                    onCheckRulesClick()
                }
            }
            val listData = viewModel.listData.value
            items(listData) { item ->
                RuleInfoCard(item) {
                    onRuleClick(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
            if (viewModel.showLoader.value && viewModel.listData.value.isNotEmpty()) {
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
            }
        }
    }

    if (viewModel.showExportLoader.value) {
        ProgressDialog()
    }

}

private fun saveCsvToUri(context: Context, uri: Uri, csvData: String) {
    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
        outputStream.write(csvData.toByteArray())
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RuleInfoCard(rule: Rule, onClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(R.dimen.padding_cards_content)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                rule.refRuleTypeCd?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.rule_type),
                        text = it,
                    )
                }
                rule.adjustTypeCd?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.points_rule),
                        text = it,
                        maxLines = 5
                    )
                }
                rule.valueTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.url_keyword),
                        text = it,
                    )
                }
                rule.user?.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.user_name),
                        text = it,
                        maxLines = 5
                    )
                }
                rule.pointsAdjustNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.url_points),
                        text = it,
                        maxLines = 5
                    )
                }
                rule.phonePointsAdjustNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.phone_url),
                        text = it,
                    )
                }
                rule.phoneAppPointsAdjustNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.phone_app),
                        text = it,
                        maxLines = 5
                    )
                }
                rule.appPointsAdjustNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.app_points),
                        text = it,
                    )
                }
                rule.creatDt?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.created_date),
                        text = formatDateString(
                            it, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        )
                    )
                }
                rule.modDt?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.modified_date),
                        text = formatDateString(
                            it, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        ),
                    )
                }
            }
        }
    }
}
