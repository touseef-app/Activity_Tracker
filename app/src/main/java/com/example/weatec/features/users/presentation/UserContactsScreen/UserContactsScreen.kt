package com.example.weatec.features.users.presentation.UserContactsScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.ColorType
import com.example.weatec.core.presentation.ColoredLabel
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.users.presentation.component.IconAndTextRow
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun UserContactsScreen(
    onBackClick: () -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
    ) {
        item {}

        val users = listOf(
            User("Jonathan", UserType.ADMIN),
            User("Jonathan", UserType.WMRC),
            User("Jonathan", UserType.USER),
            User("Jonathan", UserType.APP_REVIEW),
            User("Jonathan", UserType.INITIAL_REVIEW),
        )
        items(users) { item ->
            ContactInfoCard(user = item) {}
        }

    }
}

@Composable
private fun ContactInfoCard(user: User, onClick: () -> Unit) {
    CustomElevatedCard(
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp,
                    horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            IconAndTextRow(
                text = "Jonathan Groff",
                icon = null
            )

            IconAndTextRow(
                text = "mountainview1@weatec.com",
                icon = painterResource(R.drawable.ic_email),
            )

            IconAndTextRow(
                text = "Secondary",
                icon = painterResource(R.drawable.ic_contact_type),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconAndTextRow(
                    text = "(717)723-8903",
                    icon = painterResource(R.drawable.ic_phone),
                    modifier = Modifier.weight(1f),
                    showDivider = false
                )
                IconAndTextRow(
                    text = "(717)723-8903",
                    icon = painterResource(R.drawable.ic_call),
                    modifier = Modifier.weight(1f),
                    showDivider = false
                )
            }

            HorizontalDivider(
                color = LocalColors.current.horizontalDivider,
                thickness = 1.0.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(35.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                AppCheckbox(
                    false,
                    {},
                    label = "SMS",
                    labelStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                    ))

                OutlinedButton(
                    modifier = Modifier.height(25.dp),
                    onClick = {

                    },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = LocalColors.current.tabItemSelected,
                    ),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = "Edit",
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Box(
                    modifier = Modifier.clickable(onClick = {})
                ) {
                    ColoredLabel("Remove", ColorType.Orange)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        UserContactsScreen()
    }
}