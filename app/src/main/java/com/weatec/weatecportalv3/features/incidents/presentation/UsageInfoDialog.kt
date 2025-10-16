package com.weatec.weatecportalv3.features.incidents.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.LoadingRecordsView
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.EventCategory
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventCategoryCard
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventRulesCard
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun UsageInfoDialog(
    dialogLabel: String,
    titles: List<String>,
    tabIndex: MutableIntState,
    rulesState: DataState,
    rulesList: List<Rule>,
    categoryState: DataState,
    categoriesList: List<EventCategory>,
    event: Event?,
    onBackClick: () -> Unit = {},
) {

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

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
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(40.dp))

                    Text(
                        dialogLabel,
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

                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    FormTextField(
                        value = event?.createdAt ?: "",
                        isEnabled = false,
                        onValueChange = {},
                        label = stringResource(R.string.create_date),
                    )

                    FormTextField(
                        value = event?.extra?.appTitle ?: "",
                        isEnabled = false,
                        onValueChange = {},
                        label = stringResource(R.string.incident_name),
                    )

                    FormTextField(
                        value = event?.extra?.appPlatform ?: "",
                        isEnabled = false,
                        onValueChange = {},
                        label = stringResource(R.string.description),
                    )

                    TabRow(
                        selectedTabIndex = tabIndex.intValue,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        titles.forEachIndexed { index, title ->
                            Tab(
                                text = { Text(title) },
                                selected = tabIndex.intValue == index,
                                onClick = { tabIndex.intValue = index })
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                    ) {
                        when (tabIndex.intValue) {
                            0 -> {
                                when (rulesState) {
                                    DataState.Loading -> {
                                        LoadingRecordsView()
                                    }

                                    is DataState.Idle -> {}

                                    DataState.Success -> {
                                        if (rulesList.isEmpty()) {
                                            EmptyRecordsView()
                                        } else {
                                            rulesList.forEach { item ->
                                                EventRulesCard(info = item)
                                            }
                                        }
                                    }

                                    else -> {}

                                }
                            }

                            1 -> {
                                when (categoryState) {
                                    DataState.Loading -> {
                                        LoadingRecordsView()
                                    }

                                    is DataState.Idle -> {}

                                    DataState.Success -> {
                                        if (categoriesList.isEmpty()) {
                                            EmptyRecordsView()
                                        } else {
                                            categoriesList.forEach { item ->
                                                EventCategoryCard(
                                                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
                                                    item = item
                                                )
                                            }
                                        }
                                    }

                                    else -> {}

                                }
                            }

                        }
                    }

                }

                Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_content)))

            }
        }
    }
}
