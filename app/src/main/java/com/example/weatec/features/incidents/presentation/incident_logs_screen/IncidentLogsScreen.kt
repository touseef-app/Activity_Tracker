package com.example.weatec.features.incidents.presentation.incident_logs_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun IncidentLogsScreen(
    onBackClick: () -> Unit = {}
) {

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.incident_logs), onLeftClick = {
            onBackClick()
        })

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            item {}

            val logs = listOf("a","b","c")
            items(logs) { item ->
                LogCard()
            }

            item {}
        }
    }
}

@Composable
private fun LogCard() {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(horizontal =  dimensionResource(R.dimen.padding_cards_content))
                .padding(top =  dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {
            Text(
                "Incident status changed from UNREVIEWED to AWAITING WMRC", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(
                    modifier = Modifier,
                    text = "Jack",
                    icon = painterResource(id = R.drawable.ic_name)
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = "02-03-2025 11:59 PM",
                    icon = painterResource(id = R.drawable.ic_clock)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        IncidentLogsScreen(
            onBackClick = {})
    }
}