package com.weatec.weatecportalv3.features.system_rules.presentation.check_rules

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.AtLeastOneRequiredValidator
import com.weatec.weatecportalv3.core.utils.DropDownAtLeastOneRequiredValidator
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.system_rules.data.EventRule
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CheckRulesScreen(
    viewModel: CheckRulesViewModel = hiltViewModel(),
    onRuleClick: (ruleId: Int) -> Unit,
    onBackClick: () -> Unit,
) {
    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()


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

    if (viewModel.showLoader.value) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

//    AnimatedVisibility(
//        visible = (!viewModel.showLoader.value && viewModel.siteRulesData.value?.eventRules.isNullOrEmpty()),
//        enter = fadeIn(),
//        exit = fadeOut()
//    ) {
//        NoContentView(
//            "No Rules found",
//            icon = painterResource(R.drawable.drawer_contacts),
//        )
//    }

    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.check_rules
            ),
            leftIcon = painterResource(R.drawable.ic_back),
            onLeftClick = {
                onBackClick()
            },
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
                FormTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = viewModel.url.value,
                    onValueChange = {
                        viewModel.url.value = it
                    },
                    label = stringResource(R.string.url) + ":",
                    validator = AtLeastOneRequiredValidator(stringResource(R.string.url), viewModel.pageTitle.value, stringResource(R.string.page_title)),
                    isFormSubmit = viewModel.isFormSubmitted.value
                )
            }

            item {
                FormTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = viewModel.pageTitle.value,
                    onValueChange = {
                        viewModel.pageTitle.value = it
                    },
                    label = stringResource(R.string.page_title) + ":",
                    validator = AtLeastOneRequiredValidator(
                        stringResource(R.string.page_title),
                        viewModel.url.value,
                        stringResource(R.string.url)
                    ),
                    isFormSubmit = viewModel.isFormSubmitted.value
                    )
            }

            item{
                AppFilledButton(
                    text = stringResource(R.string.submit),
                    modifier = Modifier,
                ) {
                    viewModel.validateAndFetchData()
                }
            }

            val listData = viewModel.siteRulesData.value?.eventRules ?: emptyList()
            items(listData) { item ->
                RuleInfoCard(item) {
                    onRuleClick(item.ruleId ?: -1)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
        }
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RuleInfoCard(rule: EventRule, onClick: () -> Unit) {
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
                rule.ruleId?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.rule_id),
                        text = it.toString(),
                    )
                }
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
                    )
                }
                rule.totalPointsNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.url_points),
                        text = it,
                    )
                }
                rule.valueTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.keywords_url),
                        text = it,
                    )
                }
            }
        }
    }
}
