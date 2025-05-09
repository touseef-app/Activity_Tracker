package com.example.weatec.features.incidents.presentation.incidents_list

import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.drawer.DrawerController
import com.example.weatec.features.drawer.LocalDrawerController
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.features.incidents.presentation.components.IncidentInfoCard
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun IncidentsListScreen(
    viewModel: IncidentsListViewModel = hiltViewModel(),
    onFilterClick: () -> Unit,
    onIncidentClick: (Incident) -> Unit
) {
    val drawerController = LocalDrawerController.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.incidents
            ), leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                drawerController.open()
            }, rightView = {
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
                        }, modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_filter), contentDescription = null
                        )
                    }
                }
            })

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            val list = viewModel.incidents.value
            items(list) { item ->
                IncidentInfoCard(item) {
                    onIncidentClick(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }
    WeatecTheme {
        CompositionLocalProvider(LocalDrawerController provides drawerController) {
            IncidentsListScreen(onFilterClick = {}, onIncidentClick = {})
        }
    }
}