package com.example.weatec.features.users.presentation.component

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.features.users.data.RuleData
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun RulesSpecificToUser(
    viewModel: RulesSpecificToUserViewModel,
) {
    val context = LocalContext.current
    val userRulesState by viewModel.userRulesState.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {

        snapshotFlow { userRulesState.dataState }
            .collect { state ->
                when (state) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == userRulesState.rulesList.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

//    if (viewModel.showLoader.value && viewModel.currentPage == 1) {
//        Box(
//            modifier = Modifier.fillMaxSize(),
//            contentAlignment = Alignment.Center
//        ) {
//            Loader()
//        }
//    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
    ) {
        item {}

        items(userRulesState.rulesList) { item ->
            RulesCard(
                info = item,
            )
        }

        item {
            Spacer(modifier = Modifier.padding(5.dp))
            if (userRulesState.rulesList.isEmpty()){
                NoContentView(
                    "No Record found",
                    icon = painterResource(R.drawable.tab_devices),
                )
            }
        }

        if (viewModel.showLoader.value && viewModel.currentPage > 1) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }
        }

        item {}
    }
    if (viewModel.showLoader.value && viewModel.currentPage == 1) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }
}

@Composable
private fun RulesCard(
    modifier: Modifier = Modifier,
    info: RuleData,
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
                text = info.value ?: "", icon = null,
                border = SideBorder.BOTTOM,
                textStyle = TextStyle(
                    fontSize = 14.sp
                )
            )

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Start Time",
                    text = info.startTime ?: "",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "End time",
                    text = info.endTime ?: "",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category",
                    text = "info.category",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Type",
                    text = info.type ?: "",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "User ID",
                    text = info.userId ?: "",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Device ID",
                    text = info.deviceId ?: "",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Points",
                    text = info.points ?: "",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Final Y/N",
                    text = info.finalYN ?: "",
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
            hiltViewModel()
        )
    }
}