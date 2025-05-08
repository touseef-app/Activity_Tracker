package com.example.weatec.features.users.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.features.users.data.ChurchDirectoryLogin
import com.example.weatec.features.users.data.UserRules
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun RulesSpecificToUser(rules: List<UserRules>) {

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
    ) {
        item {}

        val users = rules
        items(users) { item ->
            RulesCard(
                info = item,
            )
        }

        item {}
    }
}

@Composable
private fun RulesCard(
    modifier: Modifier = Modifier,
    info: UserRules,
) {
    CustomElevatedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding( horizontal =  dimensionResource(R.dimen.padding_cards_content))
                .padding( bottom =  dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            IconAndTextRow(
                text = info.keyword, icon = null
            )

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Start Time",
                    text = info.startTime,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "End time",
                    text = info.endTime,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category",
                    text = info.category,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Type",
                    text = info.type,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "User ID",
                    text = info.userId,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Device ID",
                    text = info.deviceId,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Points",
                    text = info.points,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Final Y/N",
                    text = info.finalYN,
                )
            }

//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))

        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        RulesSpecificToUser(
            listOf(
                UserRules()
            )
        )
    }
}