package com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import java.io.File

@Composable
fun SendEmailDialog(
    viewModel: SendEmailDialogViewModel,
    showDialog: Boolean,
    file: File?,
    reportTitle: String,
    onDismiss: () -> Unit,
    actionTitle: String = "Send",
    cancelTitle: String = "Cancel",
    actionColor: Color = MaterialTheme.colorScheme.primary
) {
    if (!showDialog) return

    val context = LocalContext.current
    val email by viewModel::email
    val submitAttempted by viewModel::submitAttempted

    LaunchedEffect(Unit) {

        snapshotFlow { viewModel.sendEmailState.value }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                        viewModel.reset()
                        onDismiss()
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }
    Dialog(
        onDismissRequest = {
            viewModel.reset()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = !viewModel.showLoader.value, dismissOnClickOutside = !viewModel.showLoader.value)
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = "Send Report via Email",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W800)
                    )

                    IconButton(onClick = {
                        viewModel.reset()
                        onDismiss()
                    }) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    stringResource(R.string.type_in_the_email_address_es),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(10.dp))

                FormTextField(
                    value = email,
                    onValueChange = viewModel::onEmailChanged,
                    validator = EmailValidator(),
                    isFormSubmit = submitAttempted
                )

                Spacer(Modifier.height(32.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    AppOutlinedFilledButton(
                        modifier = Modifier.weight(1f).height(40.dp),
                        text = cancelTitle,
                        onClick = {
                            viewModel.reset()
                            onDismiss()
                        }
                    )

                    AppFilledButton(
                        modifier = Modifier.weight(1f).height(40.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = actionColor),
                        text = actionTitle,
                        onClick = {
                            if (file != null && EmailValidator().validate(email).isValid){
                                viewModel.onConfirm(file, reportTitle)
                            }
                        }
                    )
                }
            }
            if (viewModel.showLoader.value) {
                Box(
                    modifier = Modifier.matchParentSize()
                        .pointerInput(Unit) {}
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
//        SendEmailDialog(true, onDismiss = {}, onConfirm = {})
    }
}