package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun CustomAlertDialog(
    title: String = "",
    message: String = "",
    actionTitle: String? = "OK",
    actionColor: Color = MaterialTheme.colorScheme.primary,
    cancelTitle: String? = "Cancel",
    dismissOnBackPress: Boolean = false,
    dismissOnClickOutside: Boolean = false,
    onAction: () -> Unit = {},
    onCancel: () -> Unit = {},
    onDismissRequest: () -> Unit = {}
) {

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = dismissOnClickOutside,
            dismissOnBackPress = dismissOnBackPress),
        onDismissRequest = onDismissRequest
    ) {
        Column(
            modifier = Modifier
                .padding(
                    start = dimensionResource(R.dimen.padding_20),
                    end = dimensionResource(R.dimen.padding_20),
                    bottom = dimensionResource(R.dimen.padding_20),
                    top = dimensionResource(R.dimen.padding_10),
                )
                .background(
                    shape = RoundedCornerShape(dimensionResource(R.dimen.padding_20)),
                    color = MaterialTheme.colorScheme.surface
                )
                .padding(
                    start = dimensionResource(R.dimen.padding_20),
                    end = dimensionResource(R.dimen.padding_20),
                    top = dimensionResource(R.dimen.padding_20),
                    bottom = dimensionResource(R.dimen.padding_30),
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {


            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 20.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                if (cancelTitle != null) {
                    AppOutlinedFilledButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        text = cancelTitle,
                        contentPadding = PaddingValues(0.dp),
                        onClick = { onCancel() }
                    )
                }
                if (actionTitle != null) {
                    AppFilledButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = actionColor
                        ),
                        contentPadding = PaddingValues(0.dp),
                        text = actionTitle,
                        onClick = { onAction() }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        CustomAlertDialog("Alert Title", "Alert Message") { }
    }
}