package com.example.weatec.features.incidents.presentation.incident_comments_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.SelectableButton
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.incidents.presentation.incident_logs_screen.IncidentLogsScreen
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun IncidentCommentsScreen(
    onBackClick: () -> Unit = {}
) {

    var comment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.comments), onLeftClick = {
            onBackClick()
        })

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            item {}

            val logs = listOf("a", "b", "c","a", "b", "c","a", "b", "c","a", "b", "c")
            items(logs) { item ->
                LogCard()
            }

            item {}
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    clip = false
                )
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .padding(
                        dimensionResource(R.dimen.padding_screens)
                    ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    value = comment,
                    onValueChange = { comment = it},
                    placeholder = "Add Comment",
                    modifier = Modifier.weight(1f),
                )

                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(vertical = 0.dp),
                    onClick = {

                    }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.AutoMirrored.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.rotate(-40f)
                        )
                        Text("send")
                    }
                }

            }
        }
    }
}

@Composable
private fun LogCard() {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                .padding(top = dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {
            Text(
                "Combined 12 incidents into one. Incident numbers 469654, 469676, 469677, 469713, 470955, 476957, 494882, 496318, 500196, 501722, 505723, were added to 335885",
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(
                    modifier = Modifier,
                    text = "44179",
                    icon = painterResource(id = R.drawable.comment_id)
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
        IncidentCommentsScreen(
            onBackClick = {})
    }
}