package com.example.weatec.features.usage_record.presentation.usage_record_list_screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
//import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.drawer.DrawerController
import com.example.weatec.features.drawer.LocalDrawerController
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UsageRecordListScreen(
    onFilterClick: () -> Unit,
    onRecordClick: (UsageRecord) -> Unit
) {

    val drawerController = LocalDrawerController.current

    val usageRecords = remember {
        mutableStateOf<List<UsageRecord>>(
            listOf(
                UsageRecord(
                    title = "General Concept of FnB Budgeting",
                    score = "750.00",
                    appName = "Facebook",
                    appPackageName = "martincentre@emypeople.net",
                    type = "visited Url",
                    unScoreAble = "false",
                    url = "https://www.figma.com/design/iSCA1fKSLRkH1n6o1YZRS5/BOSEDU---Business-Education-App--Community-?node-id=2085-2740&t=aObB6ngbY3aNoGQz-0",
                    userName = "Johanas",
                    createdAt = "22-03-2025 11:59 PM"
                    ),
                UsageRecord(
                    title = "General Concept of FnB Budgeting",
                    score = "750.00",
                    appName = "Facebook",
                    appPackageName = "martincentre@emypeople.net",
                    type = "visited Url",
                    unScoreAble = "false",
                    url = "https://www.figma.com/design/iSCA1fKSLRkH1n6o1YZRS5/BOSEDU---Business-Education-App--Community-?node-id=2085-2740&t=aObB6ngbY3aNoGQz-0",
                    userName = "Johanas",
                    createdAt = "22-03-2025 11:59 PM"
                    ),
                UsageRecord(
                    title = "General Concept of FnB Budgeting",
                    score = "750.00",
                    appName = "Facebook",
                    appPackageName = "martincentre@emypeople.net",
                    type = "visited Url",
                    unScoreAble = "false",
                    url = "https://www.figma.com/design/iSCA1fKSLRkH1n6o1YZRS5/BOSEDU---Business-Education-App--Community-?node-id=2085-2740&t=aObB6ngbY3aNoGQz-0",
                    userName = "Johanas",
                    createdAt = "22-03-2025 11:59 PM"
                ),
                UsageRecord(
                    title = "General Concept of FnB Budgeting",
                    score = "750.00",
                    appName = "Facebook",
                    appPackageName = "martincentre@emypeople.net",
                    type = "visited Url",
                    unScoreAble = "false",
                    url = "https://www.figma.com/design/iSCA1fKSLRkH1n6o1YZRS5/BOSEDU---Business-Education-App--Community-?node-id=2085-2740&t=aObB6ngbY3aNoGQz-0",
                    userName = "Johanas",
                    createdAt = "22-03-2025 11:59 PM"
                )
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.usage_records
            ),
            leftIcon = painterResource(R.drawable.hamburger),
            onLeftClick = {
                drawerController.open()
            },
            rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        {
                            onFilterClick()
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_filter),
                            contentDescription = null
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            items(usageRecords.value) { item ->
                UserRecordCard(item) {
                    onRecordClick(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
        }
    }
}

@Composable
fun UserRecordCard(usageRecord: UsageRecord, onClick: () -> Unit) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = usageRecord.title ?: "",
                    icon = null,
                    textStyle = TextStyle(
                        fontWeight = FontWeight.SemiBold
                    ),
                    hideDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = usageRecord.score ?: "",
                    icon = painterResource(id = R.drawable.ic_flag),
                    tint = MaterialTheme.colorScheme.onSurface,
                    textStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                    hideDivider = false
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "App Name",
                    text = usageRecord.appName ?: "",
                    )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "App Package Name",
                    text = usageRecord.appPackageName ?: "",
                    )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Type",
                    text = usageRecord.type ?: "",
                    )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Unscorable",
                    text = usageRecord.unScoreAble ?: "",
                    )
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HeadingWithText(
                modifier = Modifier.fillMaxWidth(),
                headingText = "URL",
                text = usageRecord.url ?: "",
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HorizontalDivider(
                modifier = Modifier
                    .padding(horizontal = 2.dp),
                color = LocalColors.current.horizontalDivider,
                thickness = 1.0.dp
            )

//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = usageRecord.userName ?: "",
                    icon = painterResource(R.drawable.ic_name),
                    textStyle = TextStyle(color = MaterialTheme.colorScheme.surfaceVariant)
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = usageRecord.createdAt ?: "",
                    icon = painterResource(R.drawable.ic_clock),
                    textStyle = TextStyle(color = MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
private fun UsageRecordListScreenPreview() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }
    WeatecTheme {
        CompositionLocalProvider(LocalDrawerController provides drawerController) {
            UsageRecordListScreen(onFilterClick =  {}, onRecordClick = {})
        }
    }
}