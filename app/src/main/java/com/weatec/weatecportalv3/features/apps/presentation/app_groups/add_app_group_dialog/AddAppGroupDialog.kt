package com.weatec.weatecportalv3.features.apps.presentation.app_groups.add_app_group_dialog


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
fun AddAppGroupDialog(
    viewModel: AddAppGroupViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onCreate: () -> Unit = {}
) {

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var name = remember { mutableStateOf("") }

    var vaidateForm = remember { mutableStateOf(false) }

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        val context = LocalContext.current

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
                        stringResource(R.string.add_app_group),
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
                    name.value,
                    { name.value = it },
                    label = stringResource(R.string.app_group_name) + ":",
                    validator = NotEmptyValidator("Name"),
                    isFormSubmit = vaidateForm.value,
                )

                TonalButton(
                    text = "Create New App Group", icon = {
                        if (viewModel.showLoader.value) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp), color = Color.White
                            )
                        }
                    }, iconAlignment = Alignment.CenterEnd
                ) {
                    if (!viewModel.showLoader.value) {
                        vaidateForm.value = true
                        if (name.value.isNotEmpty()) {
                            viewModel.createNewAppGroup(name.value) {
                                onCreate()
                            }
                        }
                    }
                }
            }
        }
    }
}