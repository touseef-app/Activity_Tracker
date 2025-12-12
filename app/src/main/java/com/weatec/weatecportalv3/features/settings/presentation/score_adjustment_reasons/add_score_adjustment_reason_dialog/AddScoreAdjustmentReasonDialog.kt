package com.weatec.weatecportalv3.features.settings.presentation.score_adjustment_reasons.add_score_adjustment_reason_dialog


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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AddScoreAdjustmentReasonDialog(
    viewModel: AddScoreAdjustmentReasonViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onCreate: () -> Unit = {}
) {

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        val context = LocalContext.current
        var validateForm = remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            viewModel.uiEvent.collectLatest { event ->
                when (event) {
                    is DefaultUiEvent.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DefaultUiEvent.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                        onCreate()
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
                        stringResource(R.string.create_score_adjustment_reason),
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
                    viewModel.reasonName.value,
                    { viewModel.reasonName.value = it },
                    label = stringResource(R.string.name),
                    validator = NotEmptyValidator("Name"),
                    isFormSubmit = validateForm.value
                )

                TonalButton(
                    text = "Create", icon = {
                        if (viewModel.showLoader.value) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp), color = Color.White
                            )
                        }
                    }, iconAlignment = Alignment.CenterEnd
                ) {
                    if (!viewModel.showLoader.value) {
                        validateForm.value = true
                        viewModel.createNewGroup()
                    }
                }
            }
        }
    }
}