package com.weatec.weatecportalv3.features.incidents.presentation.incident_comment

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppTextField
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun IncidentCommentScreen(
    viewModel: IncidentCommentViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {

    var showLoader by remember { mutableStateOf(false) }
    val tintColor = LocalColors.current.textFieldHint
    val context = LocalContext.current

    val titleStyle = TextStyle(
        fontFamily = primaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = tintColor
    )

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    showLoader = true
                }

                is DefaultUiEvent.Success -> {
                    showLoader = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onBackClick()
                }

                is DefaultUiEvent.Error -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.add_comment), onLeftClick = {
            onBackClick()
        }, rightView = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
            }
        })
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {
                CustomElevatedCard {
                    Column(
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Enter Comment", style = titleStyle
                            )

                        }
                        AppTextField(
                            viewModel.newComment.value,
                            { viewModel.newComment.value = it },
                            height = 80.dp,
                            multiLine = true,
                            borderColor = tintColor,
                            textStyle = TextStyle(
                                fontSize = 12.sp, color = tintColor
                            )
                        )


                    }
                }
            }

            item {
                AppFilledButton(Modifier.fillMaxWidth(), stringResource(R.string.save)) {
                    viewModel.addIncidentComment()
                }
            }

            }

    }

    if (showLoader) {
        ProgressDialog()
    }

}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        IncidentCommentScreen (
            onBackClick = {})
    }
}