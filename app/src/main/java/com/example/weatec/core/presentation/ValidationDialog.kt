package nl.qrfit.qrfit.view.registration.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.weatec.R
import com.example.weatec.core.presentation.AppFilledButton

@Composable
fun ValidationDialog(
    showAlertDialog: MutableState<Boolean>,
    title: String = "",
    message: String = "",
    onYes: () -> Unit
) {

    Dialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = { showAlertDialog.value = false }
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


            Text(text = title,
                style = MaterialTheme.typography.headlineLarge)

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))

            Text(text = message,
                style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))

            AppFilledButton(
                modifier = Modifier
                    .fillMaxWidth(),
                text = stringResource(id = R.string.ok),
                onClick = { onYes() }
            )
        }
    }
}