package com.weatec.weatecportalv3.features.my_account.presentation.user_devices_count


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun UserDevicesCountScreen(
    viewModel: UserDevicesCountViewModel = hiltViewModel(),
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val viewState by viewModel.userDevicesCountState.collectAsState()


    LaunchedEffect(Unit) {
        snapshotFlow { viewState.getState }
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

    LaunchedEffect(Unit) {
        snapshotFlow { viewState.updateState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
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
                stringResource(
                    id = R.string.device_count
                ),
                leftIcon = painterResource(R.drawable.hamburger),
                onLeftClick = {
                    drawerController.open()
                },
            )
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier.padding(paddingValues)
                    .padding(dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    stringResource(
                        id = R.string.device_count_message,
                        viewState.count ?: 0,
                        viewState.billableDevicesCount ?: 0
                    ),
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                FormTextField(
                    value = viewModel.countValue.value,
                    onValueChange = {
                        viewModel.countValue.value = it.filter { ch -> ch.isDigit() }.take(9) // max safe Int digits
                    },
                    label = null,
                    keyboardType = KeyboardType.Number,
                    validator = NotEmptyValidator(stringResource(R.string.device_count)),
                    isFormSubmit = viewModel.validateForm.value,
                )

                AppFilledButton(
                    text = stringResource(id = R.string.save),
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    viewModel.validateForm.value = true
                    viewModel.validateAndUpdate()
                }

            }
        }
    )

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }
}

