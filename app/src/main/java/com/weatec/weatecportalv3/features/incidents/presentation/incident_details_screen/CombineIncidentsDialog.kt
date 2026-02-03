package com.weatec.weatecportalv3.features.incidents.presentation.incident_details_screen

import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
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
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.presentation.CommonDataViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.components.IncidentInfoCard
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun CombineIncidentsDialog(
    dialogTitle: String,
    isLoading: Boolean,
    incidents: List<Incident>, onBackClick: () -> Unit, onSaveClick: (List<Incident>) -> Unit,
    commonDataViewModel: CommonDataViewModel,
) {


    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        val selectedIncidents = remember { mutableStateListOf<Incident>() }
        val isDarkTheme = isSystemInDarkTheme()
        val showLoading = remember { mutableStateOf(false) }

        CustomElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(
                    top = paddingTop, bottom = paddingBottom.times(2.0f) + paddingTop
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
                        dialogTitle,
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

                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        item {}

                        if (incidents.isNotEmpty()) {
                            items(incidents) { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isSelected = (item in selectedIncidents)
                                    AppCheckbox(
                                        isSelected, onCheckedChange = {
                                            if (item in selectedIncidents) {
                                                selectedIncidents.remove(item)
                                            } else {
                                                selectedIncidents.add(item)
                                            }
                                        })

                                    val cardColors =
                                        if (isDarkTheme)
                                            CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                                        else CardDefaults.elevatedCardColors()
                                    IncidentInfoCard(
                                        item,
                                        hideCongregation = true,
                                        cardColors = cardColors,
                                        commonDataViewModel = commonDataViewModel
                                    ) {
                                        if (item in selectedIncidents) {
                                            selectedIncidents.remove(item)
                                        } else {
                                            selectedIncidents.add(item)
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                EmptyRecordsView()
                            }
                        }

                        item {}

                    }
                }

                TonalButton(
                    text = stringResource(R.string.save), icon = {
                        if (showLoading.value) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp), color = Color.White
                            )
                        }
                    }, iconAlignment = Alignment.CenterEnd
                ) {
                    if (selectedIncidents.isNotEmpty()) {
                        showLoading.value = true
                        onSaveClick(selectedIncidents)
                    }
                }

            }
        }
    }
}