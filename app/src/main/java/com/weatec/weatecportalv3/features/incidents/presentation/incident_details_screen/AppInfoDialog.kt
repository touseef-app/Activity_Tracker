package com.weatec.weatecportalv3.features.incidents.presentation.incident_details_screen

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.features.apps.data.AppDeviceCategory
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.apps.presentation.components.CategorizationInfoCard
import com.weatec.weatecportalv3.features.apps.presentation.components.CategorizationInfoCardViewModel
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.AppCommonDataViewModel
import com.weatec.weatecportalv3.features.incidents.data.IncidentApp
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlin.String

@Composable
fun AppInfoDialog(
    categorizationInfoCardViewModel: CategorizationInfoCardViewModel,
    groupedAppGuidelineCategories: Map<String, List<AppGuidelineCategory>>,
    refCategoryLevelsList: List<RefCategoryLevel>,
    appTypesList: List<AppType>,
    app: IncidentApp,
    image: Bitmap? = null,
    imageTitle: String? = null,
    imageDescription: String? = null,
    onBackClick: () -> Unit = {},
) {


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
                        stringResource(R.string.app_data), modifier = Modifier, style = TextStyle(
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
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopStart,
                            )
                        }
                    }
                    if (imageTitle != null) {
                        Row {
                            Text(
                                "Title: $imageTitle", style = TextStyle(
                                    fontFamily = primaryFontFamily,
                                    fontSize = 12.sp, color = LocalColors.current.textFieldHint
                                )
                            )
                        }
                    }
                    if (imageDescription != null) {
                        Text(
                            "Description: $imageDescription", style = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 12.sp, color = LocalColors.current.textFieldHint
                            )
                        )
                    }

                    FormTextField(
                        value = app.appName ?: "",
                        onValueChange = {},
                        label = stringResource(R.string.name),
                        isEnabled = false
                    )

                    FormTextField(
                        value = app.appPackageName ?: "",
                        onValueChange = {},
                        label = stringResource(R.string.app_package),
                        isEnabled = false
                    )

                    CategorizationInfoCard(
                        categorizationInfoCardViewModel,
                        groupedAppGuidelineCategories,
                        refCategoryLevelsList,
                        appTypesList,
                        canUpdateApp = false,
                        forceDisable = true
                    )

                    /*
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            CategoryInfo(
                                category = app.categorization?.otherDevice,
                                title = "Other Devices",
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            CategoryInfo(
                                category = app.categorization?.phone,
                                title = "Phones",
                            )
                        }
                    }
                    */

                    FormTextField(
                        app.appDescription ?: "",
                        { },
                        height = 80.dp,
                        multiLine = true,
                        label = stringResource(R.string.reviewer_notes),
                        isEnabled = false
                    )
//
//                    FormTextField(
//                        value = dataState.event.description ?: (dataState.event.title ?: ""),
//                        onValueChange = {},
//                        label = stringResource(R.string.description),
//                        isEnabled = false
//                    )


                    Spacer(modifier = Modifier.height(5.dp))
                }
            }
        }
    }
}

@Composable
private fun CategoryInfo(category: AppDeviceCategory?, title: String) {

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components)),
    ) {
        Text(
            title,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
            )
        )

        FormTextField(
            value = category?.categoryName ?: "",
            onValueChange = {},
            label = stringResource(R.string.category),
            isEnabled = false
        )
        FormTextField(
            value = category?.appTypeName ?: "",
            onValueChange = {},
            label = stringResource(R.string.type),
            isEnabled = false
        )
        FormTextField(
            value = category?.categoryLevel ?: "",
            onValueChange = {},
            label = stringResource(R.string.score_level),
            isEnabled = false
        )
    }
}