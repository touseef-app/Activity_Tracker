package com.example.weatec.core.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun CustomDialog(
    dialogTitle: String = "",
    primaryButtonTitle: String = "",
    secondaryButtonTitle: String = "",
    onPrimaryClick: () -> Unit = {},
    onSecondaryClick: () -> Unit = {},
    onCloseClick: () -> Unit = {},
    content: (@Composable ColumnScope.() -> Unit)
) {

    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.ime.asPaddingValues()),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
//            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!dialogTitle.isEmpty()) {
                    Text(
                        dialogTitle,
                        modifier = Modifier
                            .padding(end = dimensionResource(R.dimen.padding_horizontal_buttons))
                            .weight(1f),
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                } else {
                    Spacer(modifier = Modifier)
                }
                IconButton(
                    onCloseClick,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_cross),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
//            Box(
//                modifier = Modifier.padding(bottom = 20.dp)
//            ) {
                content()
//            }
            Row(
                modifier = Modifier.padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                if (!secondaryButtonTitle.isEmpty()) {
                    AppOutlinedFilledButton(
                        text = secondaryButtonTitle,
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        onSecondaryClick()
                    }
                }
                if (!primaryButtonTitle.isEmpty()) {
                    AppFilledButton(
                        modifier = Modifier
                            .weight(1f),
                        primaryButtonTitle,
                    ) {
                        onPrimaryClick()
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        CustomDialog(
//            dialogTitle = "Hello",
            primaryButtonTitle = "Search",
            secondaryButtonTitle = "Close",
            onPrimaryClick = {},
            onSecondaryClick = {},
            onCloseClick = {}) {
            LazyColumn {
                item {
                    Text("erferfe")
                }
            }
        }
    }
}