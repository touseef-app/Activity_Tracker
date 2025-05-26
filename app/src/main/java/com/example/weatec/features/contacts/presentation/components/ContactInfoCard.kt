package com.example.weatec.features.contacts.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.R
import com.example.weatec.features.contacts.data.Contact

@Composable
fun ContactInfoCard(
    contact: Contact,
    rightView: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {

    CustomElevatedCard(
        onClick = onClick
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
                text = contact.name ?: "N/A",
                icon = painterResource(R.drawable.ic_name),
                rightView = rightView,
                border = SideBorder.BOTTOM
            )

            IconAndTextRow(
                text = contact.companyName ?: "N/A",
                icon = painterResource(R.drawable.ic_company),
            )

            IconAndTextRow(
                text = contact.email ?: "N/A",
                icon = painterResource(R.drawable.ic_email),
            )

            IconAndTextRow(
                text = contact.fullAddress,
                icon = painterResource(R.drawable.ic_location),
                border = SideBorder.BOTTOM
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    IconAndTextRow(
                        modifier = Modifier,
                        text = contact.phone ?: "N/A",
                        icon = painterResource(R.drawable.ic_call)
                    )
                }
                VerticalDivider(
                    modifier = Modifier.height(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    IconAndTextRow(
                        modifier = Modifier,
                        text = contact.cell ?: "N/A",
                        icon = painterResource(R.drawable.ic_call)
                    )
                }
            }
        }
    }
}