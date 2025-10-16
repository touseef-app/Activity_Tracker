package com.weatec.weatecportalv3.features.dashboard.presentation.openIncidents

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.features.dashboard.data.api.OpenIncident
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView

@Composable
fun OpenIncidentsScreen(
    viewModel: OpenIncidentsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onOpenUserIncidents: (Int, String) -> Unit,
) {
    var showLoader by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val openIncidentState by viewModel.openIncidentsState.collectAsState()


    if (openIncidentState.openIncidentsUiState == DataState.Loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            ,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.open_incidents), onLeftClick = {
            onBackClick()
        })

        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
//            val commentsList = viewModel.users.value
            items(openIncidentState.openIncidentsList) { item ->
                IncidentRow(item) { id, userName ->
                    onOpenUserIncidents(id, userName)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(dimensionResource(R.dimen.padding_between_content)))
            }
        }

    }
    AnimatedVisibility(
        visible = (openIncidentState.openIncidentsUiState != DataState.Loading && openIncidentState.openIncidentsList.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "There are no records to display",
            icon = null,
        )
    }
}

@Composable
private fun IncidentRow(item: OpenIncident, onClick: (Int, String) -> Unit) {
    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = { item.userName?.let { onClick(item.userId ?: 0, it) } },
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconAndTextRow(
                modifier = Modifier,
                text = item.userName ?: "",
                icon = painterResource(id = R.drawable.ic_name)
            )
            Spacer(Modifier.weight(1f))
            IconAndTextRow(
                modifier = Modifier,
                text = item.incidentsCount.toString(),
                icon = painterResource(id = R.drawable.comment_id)
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_10)))
            Icon(
                painter = painterResource(id = R.drawable.chevron_right),
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OpenIncidentsPreview() {
    WeatecTheme {
//        OpenIncidentsScreen(onOpenUserIncidents = {})
    }
}