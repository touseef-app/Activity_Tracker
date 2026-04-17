package com.weatec.weatecportalv3.features.incidents.presentation.adjust_score_dialog


import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.FlagColor
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.ScoreValidator
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.incidents.data.GuidelineCategory
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentFlag
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentReason
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlin.math.roundToInt

@Composable
fun AdjustScoreDialog(
    viewModel: AdjustScoreViewModel,
    adjustingRuleForUnreviewedFlag: Boolean = false,
    adjustingRuleAndScoreForUnreviewedFlag: Boolean = false,
    dialogLabel: String,
    incident: Incident,
    onBackClick: () -> Unit = {},
    onUpdate: () -> Unit = {}
) {

    val dataState by viewModel.dataState.collectAsState()

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        val context = LocalContext.current

//        LaunchedEffect(dataState.updateScoreState) {
//            if (dataState.updateScoreState == DataState.Success) {
//                AppToast.makeText(context, "Score updated successfully", Toast.LENGTH_LONG).show()
//                onUpdate()
//            }
//        }

        LaunchedEffect(Unit) {
            snapshotFlow { dataState.unreviewedRuleAndScoreAdjState }
                .collect { dataState ->
                    when (dataState) {
                        is DataState.Loading -> { viewModel.showLoader.value = true }
                        is DataState.SuccessWithMessage -> {
                            viewModel.showLoader.value = false
                            AppToast.makeText(context, dataState.message, Toast.LENGTH_LONG).show()
                            onUpdate()
                            viewModel.setUnreviewedRuleAndScoreAdjState(DataState.Idle)
                        }
                        is DataState.Error -> {
                            viewModel.showLoader.value = false
                            AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                            viewModel.setUnreviewedRuleAndScoreAdjState(DataState.Idle)
                        }
                        else -> {}
                    }
                }
        }

        LaunchedEffect(Unit) {
            snapshotFlow { dataState.updateScoreState }
                .collect { dataState ->
                    when (dataState) {
                        is DataState.Loading -> { viewModel.showLoader.value = true }
                        is DataState.Success -> {
                            viewModel.showLoader.value = false
                            AppToast.makeText(context, "Score updated successfully", Toast.LENGTH_LONG).show()
                            onUpdate()
                            viewModel.setUpdateScoreState(DataState.Idle)
                        }
                        is DataState.Error -> {
                            viewModel.showLoader.value = false
                            AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                            viewModel.setUpdateScoreState(DataState.Idle)
                        }
                        else -> {}
                    }
                }
        }

        LaunchedEffect(dataState.scoreAdjustmentList) {
            if (adjustingRuleForUnreviewedFlag) {
                viewModel.selectedScoreAdjustmentFlag.value = dataState.scoreAdjustmentList.firstOrNull()
                viewModel.newScore.value = dataState.scoreAdjustmentList.firstOrNull()?.flagScoreNr ?: ""
            } else{
                viewModel.selectedScoreAdjustmentFlag.value = null
                viewModel.newScore.value = ""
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
//                horizontalAlignment = Alignment.End,
//                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(40.dp))

                    Text(
                        dialogLabel,
//                        stringResource(R.string.change_incident_score),
                        modifier = Modifier,
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    IconButton(
                        onClick = {
                            if (!viewModel.showLoader.value){
                                onBackClick()
                            }
                        }
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Column(
                    Modifier.weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    Column(
//                        Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TextWithLabel(
                            modifier = Modifier,
                            label = "Incident ID:",
                            text = "${incident.incidentId}"
                        )
                        TextWithLabel(
                            modifier = Modifier,
                            label = "Incident Name:",
                            text = incident.name ?: ""
                        )
                        TextWithLabel(
                            modifier = Modifier,
                            label = "Description:",
                            text = incident.description ?: ""
                        )
                        TextWithLabel(
                            modifier = Modifier,
                            label = "Date:",
                            text = if (incident.createdAt != null) formatDateString(
                                incident.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                            ) else "N/A"
                        )


                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Current Score: ",
                                modifier = Modifier,
                                style = TextStyle(
                                    fontFamily = primaryFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            IconAndTextRow(
                                modifier = Modifier.weight(1f),
                                text = incident.score ?: "NA",
                                icon = painterResource(id = R.drawable.ic_flag),
                                tint = FlagColor.Companion.fromString(incident.refLevelDisplayCd)?.color
                                    ?: Color.Red,
                            )
                        }
                        if (!adjustingRuleForUnreviewedFlag) {
                            TextWithLabel(
                                modifier = Modifier,
                                label = "Level:",
                                text = "${incident.status}"
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {

                        if (adjustingRuleForUnreviewedFlag) {
                            FormDropdown<ScoreAdjustmentFlag>(
                                modifier = Modifier.fillMaxWidth(),
                                options = dataState.scoreAdjustmentList,
                                selectedOption = viewModel.selectedScoreAdjustmentFlag.value,
                                onOptionSelected = {
                                    viewModel.selectedScoreAdjustmentFlag.value = it
                                    viewModel.newScore.value = it.flagScoreNr ?: ""
                                },
                                getLabel = { it.flagName ?: "" },
                                label = stringResource(R.string.quick_score_adjustment),
                                isLoading = dataState.scoreAdjustmentState == DataState.Loading,
                                showClearButton = viewModel.selectedScoreAdjustmentFlag.value != null,
                                onClearDropDown = {
                                    viewModel.selectedScoreAdjustmentFlag.value = null
                                    viewModel.newScore.value = ""
                                },
                                placeholder = "Select...",
                                validator = DropDownValidator(stringResource(R.string.quick_score_adjustment)),
                                isFormSubmit = viewModel.validateForm.value,
                                selectedOptionColor = MaterialTheme.colorScheme.onSurface,
                            )
                            // add missing validation while adjusting rules for unreviewed flags
                        } else {
                            Row(
                                modifier = Modifier,
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                            ) {

                                FormDropdown<ScoreAdjustmentFlag>(
                                    modifier = Modifier.weight(1f),
                                    options = dataState.scoreAdjustmentList,
                                    selectedOption = viewModel.selectedScoreAdjustmentFlag.value,
                                    onOptionSelected = {
                                        viewModel.selectedScoreAdjustmentFlag.value = it
                                        viewModel.newScore.value = it.flagScoreNr ?: ""
                                    },
                                    getLabel = { it.flagName ?: "" },
                                    label = stringResource(R.string.quick_score_adjustment),
                                    isLoading = dataState.scoreAdjustmentState == DataState.Loading,
                                    showClearButton = viewModel.selectedScoreAdjustmentFlag.value != null,
                                    onClearDropDown = {
                                        viewModel.selectedScoreAdjustmentFlag.value = null
                                        viewModel.newScore.value = ""
                                    },
                                    placeholder = "Select...",
                                    validator = null,
                                    selectedOptionColor = MaterialTheme.colorScheme.onSurface,
                                )

                                if (adjustingRuleAndScoreForUnreviewedFlag) {
                                    FormDropdown<GuidelineCategory>(
                                        modifier = Modifier.weight(1f),
                                        options = dataState.guidelineCategoriesList,
                                        selectedOption = viewModel.selectedGuideLineCategory.value,
                                        onOptionSelected = {
                                            viewModel.selectedGuideLineCategory.value = it
                                        },
                                        getLabel = { it.name ?: "" },
                                        label = stringResource(R.string.guidelines_category),
                                        isLoading = dataState.guidelineCategoryState == DataState.Loading,
                                        placeholder = "Select...",
                                        validator = null,
                                        selectedOptionColor = MaterialTheme.colorScheme.onSurface,
                                    )
                                } else {
                                    FormDropdown<IncidentStatus>(
                                        modifier = Modifier.weight(1f),
                                        options = dataState.statusesList,
                                        selectedOption = viewModel.status.value,
                                        onOptionSelected = { viewModel.status.value = it },
                                        getLabel = { it.description ?: "" },
                                        label = stringResource(R.string.status),
                                        isLoading = dataState.statusesState == DataState.Loading,
                                        placeholder = "Select...",
                                        validator = null,
                                        selectedOptionColor = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier,
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                            ) {
                                FormTextField(
                                    modifier = Modifier.weight(1f),
                                    value = viewModel.newScore.value.toDoubleOrNull()?.roundToInt()
                                        ?.toString() ?: "",
                                    onValueChange = {
                                        val filtered = it.filterIndexed { index, c ->
                                            c.isDigit() ||
                                                    (c == '.' && !it.take(index).contains('.')) ||
                                                    (index == 0 && c == '-')
                                        }
                                        viewModel.newScore.value = filtered
                                    },
                                    label = stringResource(R.string.new_score),
                                    keyboardType = KeyboardType.Number,
                                    validator = ScoreValidator(),
                                    isFormSubmit = viewModel.validateForm.value,
                                    textColor = MaterialTheme.colorScheme.onSurface,
                                )

                                FormDropdown<ScoreAdjustmentReason>(
                                    modifier = Modifier.weight(1f),
                                    options = dataState.scoreAdjustmentReasonList,
                                    selectedOption = viewModel.selectedScoreAdjustmentReason.value,
                                    onOptionSelected = {
                                        viewModel.selectedScoreAdjustmentReason.value = it
                                        viewModel.explanationText.value = it.reasonName ?: ""
                                    },
                                    getLabel = { it.reasonName ?: "" },
                                    label = stringResource(R.string.adjustment_reason),
                                    isLoading = dataState.adjustmentReasonState == DataState.Loading,
                                    placeholder = "Select...",
                                    validator = null,
                                    showClearButton = viewModel.selectedScoreAdjustmentReason.value != null,
                                    selectedOptionColor = MaterialTheme.colorScheme.onSurface,
                                    onClearDropDown = {
                                        viewModel.selectedScoreAdjustmentReason.value = null
                                    }
                                )
                            }
                        }


                        FormTextField(
                            height = 120.dp,
                            value = viewModel.explanationText.value,
                            onValueChange = { viewModel.explanationText.value = it },
                            label = stringResource(R.string.score_adjustment_explanation),
                            multiLine = true,
                            validator = NotEmptyValidator("Comment").takeIf { !adjustingRuleForUnreviewedFlag },
                            isFormSubmit = viewModel.validateForm.value,
                            textColor = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                }

                Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_content)))

                TonalButton(
                    text = stringResource(R.string.save), icon = {
                        if (viewModel.showLoader.value) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp), color = Color.White
                            )
                        }
                    }, iconAlignment = Alignment.CenterEnd
                ) {
                    if (!viewModel.showLoader.value) {
                        when {
                            viewModel.validateRuleAdjRequest() && adjustingRuleForUnreviewedFlag -> {
                                viewModel.adjustUnreviewedRuleAndScore(
                                    incident.incidentId ?: -1,
                                    true,
                                    deviceId = incident.deviceCD ?: ""
                                )
                            }

                            viewModel.validateForm() && adjustingRuleAndScoreForUnreviewedFlag -> {
                                viewModel.adjustUnreviewedRuleAndScore(
                                    incident.incidentId ?: -1,
                                    false,
                                    deviceId = incident.deviceCD ?: ""
                                )
                            }

                            viewModel.validateForm() && !adjustingRuleForUnreviewedFlag && !adjustingRuleAndScoreForUnreviewedFlag -> {
                                viewModel.updateScore(incident.incidentId ?: 0)
                            }
                        }
                    }
                }

            }
        }
    }
}

@Composable
private fun TextWithLabel(
    modifier: Modifier,
    label: String,
    text: String,
) {
    Row(
        modifier = modifier
    ) {
        Text(
            label, style = MaterialTheme.typography.labelSmall
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.heading_text_spacer_size)))
        Text(
            text, style = MaterialTheme.typography.labelSmall
        )
    }
}