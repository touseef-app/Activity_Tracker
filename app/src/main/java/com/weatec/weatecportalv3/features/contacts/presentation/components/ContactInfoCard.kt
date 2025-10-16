package com.weatec.weatecportalv3.features.contacts.presentation.components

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
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.ui.theme.LocalColors

@Composable
fun ContactInfoCard(
    contact: Contact,
    rightView: (@Composable () -> Unit)? = null,
    showingFromReport: Boolean = false,
    onClick: () -> Unit
) {

    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = if (showingFromReport) 10.dp else 2.dp,
                    horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
            verticalArrangement = Arrangement.spacedBy(if (showingFromReport) 10.dp else 0.dp)
        ) {
            if (!showingFromReport) {
                IconAndTextRow(
                    text = contact.name ?: "N/A",
                    icon = painterResource(R.drawable.ic_name),
                    rightView = rightView,
                    border = SideBorder.BOTTOM
                )

                contact.companyName?.let {
                    IconAndTextRow(
                        text = it,
                        icon = painterResource(R.drawable.ic_company),
                    )
                }

                contact.email?.let {
                    IconAndTextRow(
                        text = it,
                        icon = painterResource(R.drawable.ic_email),
                    )
                }
                if (contact.fullAddress.isNotEmpty()) {
                    IconAndTextRow(
                        text = contact.fullAddress,
                        icon = painterResource(R.drawable.ic_location),
//                    border = SideBorder.BOTTOM
                    )
                }
            } else {

                HeadingWithText(
                    modifier = Modifier.fillMaxWidth(),
                    headingText = "Full Name",
                    text = contact.name ?: "N/A",
                )

                contact.email?.let {
                    HeadingWithText(
                        modifier = Modifier.fillMaxWidth(),
                        headingText = "Email",
                        text = it,
                    )
                }

                HeadingWithText(
                    modifier = Modifier.fillMaxWidth(),
                    headingText = "Secondary Email",
                    text = contact.alternateEmail ?: "N/A",
                )

                Row {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "Address",
                        text = contact.address ?: "N/A",
                    )
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "City",
                        text = contact.city ?: "N/A",
                    )
                }

                Row {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "State",
                        text = contact.state ?: "N/A",
                    )
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "Alt Notification",
                        text = contact.smsAlertYN ?: "N/A",
                    )
                }

                Row {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "Phone",
                        text = contact.phone ?: "N/A",
                    )
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "Cell",
                        text = contact.cell ?: "N/A",
                    )
                }
            }

            if (!showingFromReport && (contact.phone != null || contact.cell != null)) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBorder(SideBorder.TOP, LocalColors.current.horizontalDivider),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    contact.phone?.let {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            IconAndTextRow(
                                modifier = Modifier,
                                text = it,
                                icon = painterResource(R.drawable.ic_call)
                            )
                        }
                    }
                    if (contact.phone != null && contact.cell != null) {
                        VerticalDivider(
                            modifier = Modifier.height(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    contact.cell?.let {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            IconAndTextRow(
                                modifier = Modifier,
                                text = it,
                                icon = painterResource(R.drawable.ic_call)
                            )
                        }
                    }
                }
            }
        }
    }
}