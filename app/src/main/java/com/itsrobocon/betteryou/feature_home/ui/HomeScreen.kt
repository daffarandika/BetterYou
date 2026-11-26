package com.itsrobocon.betteryou.feature_home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itsrobocon.betteryou.feature_core.components.TaskCompletionButton
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA
import com.itsrobocon.betteryou.feature_home.ui.components.ActiveTaskBottomSheet
import com.itsrobocon.betteryou.feature_home.ui.components.TaskBottomSheet
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeScreenViewModel: HomeScreenViewModel = koinViewModel(),
) {
    val uiState by homeScreenViewModel.uiState.collectAsStateWithLifecycle()
    val activeTaskSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    var activeTaskShowBottomSheet by remember { mutableStateOf(false) }
    val taskSheetState = rememberModalBottomSheetState()
    var taskShowBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Absolute.Left,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            tint = HoneyGoldCTA,
                            contentDescription = "Coin Icon",
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "${uiState.coin} Coins",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    homeScreenViewModel.loadTasks()
                    activeTaskShowBottomSheet = true
                },
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add New Task",
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            if (uiState.activeTasks.isEmpty()) {
                Text("No tasks yet")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    items(uiState.activeTasks) { task ->
                        ActiveTaskItem(
                            task = task,
                            modifier = Modifier.fillMaxWidth(),
                            toggleComplete = { isDone ->
                                homeScreenViewModel.toggleComplete(task, isDone)
                            },
                        )
                    }
                }
            }
        }

        if (activeTaskShowBottomSheet) {
            ActiveTaskBottomSheet(
                onDismissRequest = {
                    activeTaskShowBottomSheet = false
                },
                onNewTypeClick = {
                    taskShowBottomSheet = true
                },
                onAddClick = { taskId ->
                    homeScreenViewModel.onAddActiveTask(taskId)
                    activeTaskShowBottomSheet = false
                },
                sheetState = activeTaskSheetState,
                tasks = uiState.tasks,
            )
        }

        if (taskShowBottomSheet) {
            TaskBottomSheet(
                onDismissRequest = {
                    taskShowBottomSheet = false
                },
                sheetState = taskSheetState,
                name = uiState.newTaskName,
                onNameChange = homeScreenViewModel::onNewTaskNameChange,
                nameError = uiState.newTaskNameError,
                description = uiState.newTaskDescription,
                onDescriptionChange = homeScreenViewModel::onNewTaskDescriptionChange,
                descriptionError = uiState.newTaskDescriptionError,
                coinReward = uiState.newTaskCoinReward,
                onCoinRewardChange = homeScreenViewModel::onNewTaskCoinRewardChange,
                coinError = uiState.newTaskCoinRewardError,
                onSubmit = {
                    homeScreenViewModel.onSubmit()
                    taskShowBottomSheet = false
                },
            )
        }
    }
}

@Composable
fun ActiveTaskItem(
    modifier: Modifier = Modifier,
    task: HomeTaskUi = HomeTaskUi(),
    toggleComplete: (Boolean) -> Unit = {},
) {
    Card(
        modifier = modifier,
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(task.name)
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("(+")
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    tint = HoneyGoldCTA,
                    contentDescription = "coin worth",
                    modifier = Modifier.size(18.dp),
                )
                Text("${task.coinReward})")
                Spacer(Modifier.size(8.dp))
                TaskCompletionButton(
                    isDone = task.done,
                    onToggleComplete = { toggleComplete(!task.done) },
                )
            }
        }
    }
}
