package com.example.weatec.features.apps.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.features.apps.data.App


@Composable
fun SelectableAppCard(isChecked: Boolean, app: App, onClick: () -> Unit) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            IconAndTextRow(
                text = app.appName ?:"", icon = null,
                rightView = { AppCheckbox(isChecked, onCheckedChange = { onClick() }) },
                border = SideBorder.BOTTOM
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "App Package Name",
                    text = app.appPackageName ?: "",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.platform),
                    text = app.appPlatform ?: "",
                )
            }
        }
    }

}