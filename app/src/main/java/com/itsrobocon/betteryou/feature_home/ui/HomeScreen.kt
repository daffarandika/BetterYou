package com.itsrobocon.betteryou.feature_home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itsrobocon.betteryou.feature_core.components.PrimaryButton
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeScreenViewModel: HomeScreenViewModel = koinViewModel()
) {
    val uiState by homeScreenViewModel.uiState.collectAsStateWithLifecycle()
    val activeTaskSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    var activeTaskShowBottomSheet by remember { mutableStateOf(false) }
    val taskSheetState = rememberModalBottomSheetState()
    var taskShowBottomSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Absolute.Left,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            tint = HoneyGoldCTA,
                            contentDescription = "Coin Icon"
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "${uiState.coin} Coins"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    homeScreenViewModel.loadTasks()
                    activeTaskShowBottomSheet = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add New Task"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (uiState.activeTasks.isEmpty()) {
                Text("No tasks yet")
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(uiState.activeTasks) { task ->
                        Text(text = task.name)
                    }
                }
            }
        }

        if (activeTaskShowBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    activeTaskShowBottomSheet = false
                },
                sheetState = activeTaskSheetState
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .fillMaxHeight(0.4f)
                        .padding(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add to today's tasks")
                        PrimaryButton(
                            text = "+ New Type",
                            onClick = {},
                            modifier = Modifier.width(128.dp)
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier.fillMaxWidth()
                            .background(Color.Green)
                    ) {
                        items(uiState.activeTasks) { task ->
                            Text(text = task.name)
                        }
                    }
                }
            }
        }
    }
}