package com.example.weatec.features.usage_record.presentation.components

import android.R.attr.bitmap
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.EmptyRecordsView
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.LoadingRecordsView
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun EventUsageInfoDialog(
    viewModel: EventUsageInfoViewModel,
    image: Bitmap? = null,
    imageTitle: String? = null,
    imageDescription: String? = null,
    onBackClick: () -> Unit = {},
) {

    val titles = listOf("Rules For Usage", "Categories For Usage")
    var tabIndex by remember { mutableIntStateOf(0) }

    val dataState by viewModel.dataState.collectAsState()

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
                ),
            shape = RoundedCornerShape(24.dp)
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
                        stringResource(R.string.usage_info), modifier = Modifier, style = TextStyle(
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
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {

                    if (image != null) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .aspectRatio(2f), contentAlignment = Alignment.TopEnd
                        ) {
                            Image(
                                bitmap = image.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable(onClick = {
//                                    showPreview.value = true
                                    }),
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopStart,
                            )
                        }
                    }
                    if (imageTitle != null) {
                        Text(
                            imageTitle, style = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    if (imageDescription != null) {
                        Text(
                            imageDescription, style = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 12.sp, color = LocalColors.current.textFieldHint
                            )
                        )
                    }

                    FormTextField(
                        value = dataState.event.createdAt ?: "",
                        onValueChange = {},
                        label = stringResource(R.string.created_date),
                        isEnabled = false
                    )

                    FormTextField(
                        value = dataState.event.extra?.appTitle ?: "",
                        onValueChange = {},
                        label = stringResource(R.string.incident_name),
                        isEnabled = false
                    )

                    FormTextField(
                        value = dataState.event.description ?: (dataState.event.title ?: ""),
                        onValueChange = {},
                        label = stringResource(R.string.description),
                        isEnabled = false
                    )


                    TabRow(
                        selectedTabIndex = tabIndex,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        titles.forEachIndexed { index, title ->
                            Tab(
                                text = { Text(title) },
                                selected = tabIndex == index,
                                onClick = { tabIndex = index })
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    when (tabIndex) {
                        0 -> {
                            LaunchedEffect(Unit) {
                                viewModel.getRules()
                            }
                            when (dataState.eventRulesState) {
                                DataState.Loading -> LoadingRecordsView()

                                DataState.Success -> if (dataState.eventRules.isEmpty()) {
                                    EmptyRecordsView()
                                } else {
                                    dataState.eventRules.forEachIndexed { index, item ->
                                        Column {
                                            EventRulesCard(
                                                info = item,
                                                colors = CardDefaults.elevatedCardColors(
                                                    containerColor = Color.Transparent
                                                ),
                                                elevation = CardDefaults.cardElevation(
                                                    defaultElevation = 0.dp
                                                ),
                                                addShadow = false
                                            )
                                            if (index < dataState.eventRules.lastIndex) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(
                                                        horizontal = 12.dp
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                else -> {}
                            }
                        }

                        1 -> {
                            LaunchedEffect(Unit) {
                                viewModel.getCategories()
                            }
                            when (dataState.eventCategoriesState) {
                                DataState.Loading -> LoadingRecordsView()

                                DataState.Success -> if (dataState.eventCategories.isEmpty()) {
                                    EmptyRecordsView()

                                } else {
                                    dataState.eventCategories.forEachIndexed { index, item ->
                                        EventCategoryCard(item = item)
                                        if (index < dataState.eventCategories.lastIndex) {
                                            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
                                        }
                                    }
                                }

                                else -> {}

                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                }
            }
        }
    }
}