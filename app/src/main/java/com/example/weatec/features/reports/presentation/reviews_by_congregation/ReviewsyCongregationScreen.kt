package com.example.weatec.features.reports.presentation.reviews_by_congregation

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.features.reports.data.ReviewedIncident
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun ReviewsByCongregationScreen(
    viewModel: ReviewsByCongregationViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val viewState by viewModel.reviewsByCongregationState.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            index?.let {
                if ((index - 3) == viewState.reviewsByCongregationData.lastIndex) {
                    viewModel.loadNextPage()
                }
            }
        }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.dataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> { viewModel.showLoader.value = false }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        Toast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(stringResource(
                id =
                if (viewModel.getReportRequest.code == "localReviewsByCongregation")
                R.string.local_review_by_congregation
                else R.string.initial_review_by_congregation
            ), onLeftClick = {
                onBackClick()
            })
        },
        content = { paddingValues ->

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                item {}

                item {
                    Text("Date : "+
                        viewModel.getReportRequest.startDate + " to " + viewModel.getReportRequest.endDate, style = MaterialTheme.typography.bodyMedium)
                }

                item {
                    AnimatedVisibility(
                        visible = (!viewModel.showLoader.value && viewState.reviewsByCongregationData.isEmpty()),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        NoContentView(
                            "There are no records to display",
                            icon = painterResource(R.drawable.tab_incident),)
                    }
                }

                items(viewState.reviewsByCongregationData) { item ->
                    ReviewedIncidentCard(item, {} )
                }

                if (viewModel.showLoader.value && viewState.reviewsByCongregationData.isNotEmpty()) {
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

            }
        }
    )


    if (viewModel.showLoader.value && viewState.reviewsByCongregationData.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

}

@Composable
fun ReviewedIncidentCard(incident: ReviewedIncident, onClick: () -> Unit) {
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

            Text(
                incident.name ?: "", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )

            Text(
                incident.description ?: "", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )

            HeadingWithText(
                modifier = Modifier.fillMaxWidth(),
                headingText = "Reviewed By",
                text = incident.reviewedByName ?: "N/A",
            )
//            Row(
//                Modifier
//                    .drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider)
//                    .padding(bottom = 10.dp)
//            ){
//
//
//                HeadingWithText(
//                    modifier = Modifier.weight(1f),
//                    headingText = "Current Score",
//                    text = incident.score ?: "N/A",
//                )
//            }



//            Row(
//                modifier = Modifier
//                    .fillMaxWidth(),
////                horizontalArrangement = Arrangement.spacedBy(12.dp),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                IconAndTextRow(
//                    modifier = Modifier.weight(1f),
//                    text = incident.userName ?: "",
//                    icon = painterResource(R.drawable.ic_name),
////                    border = SideBorder.TOP
//                )
//                IconAndTextRow(
//                    modifier = Modifier.weight(1f),
//                    text = incident.createdAt ?: "",
//                    icon = painterResource(R.drawable.ic_clock),
////                    border = SideBorder.TOP
//                )
//            }

        }
    }
}


