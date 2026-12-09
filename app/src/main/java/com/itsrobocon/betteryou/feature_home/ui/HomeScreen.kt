package com.itsrobocon.betteryou.feature_home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itsrobocon.betteryou.feature_core.components.TaskCompletionButton
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA
import com.itsrobocon.betteryou.feature_home.ui.components.ActivateTaskItem
import com.itsrobocon.betteryou.feature_home.ui.components.TaskBottomSheet
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

enum class HomeTab(val icon: ImageVector) {
    Habits(Icons.Default.Repeat),
    Daily(Icons.Default.Today),
    Reward(Icons.Default.CardGiftcard),
    History(Icons.Default.History),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeScreenViewModel: HomeScreenViewModel = koinViewModel(),
) {
    val uiState by homeScreenViewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Daily) }
    val taskSheetState = rememberModalBottomSheetState()
    var taskShowBottomSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
        bottomBar = {
            // The add button sits outside NavigationBar because the bar clips what pokes out of it.
            Box {
                NavigationBar {
                    HomeTab.entries.forEach { tab ->
                        if (tab == HomeTab.Reward) Spacer(Modifier.weight(1f))
                        NavigationBarItem(
                            selected = tab == selectedTab,
                            onClick = { selectedTab = tab },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.name) },
                        )
                    }
                }
                AddTaskDiamondButton(
                    onClick = { taskShowBottomSheet = true },
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        },
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            when (selectedTab) {
                HomeTab.Habits -> if (uiState.tasks.isEmpty()) {
                    Text("No habits yet")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(uiState.tasks, key = { it.id }) { task ->
                            ActivateTaskItem(
                                task = task,
                                onAddClick = {
                                    homeScreenViewModel.onAddActiveTask(task.id)
                                    // Cancel the previous one so repeated taps do not queue snackbars.
                                    snackbarJob?.cancel()
                                    snackbarJob = scope.launch {
                                        snackbarHostState.showSnackbar("Added to Daily")
                                    }
                                },
                            )
                        }
                    }
                }

                HomeTab.Daily -> if (uiState.activeTasks.isEmpty()) {
                    Text("No tasks yet")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(uiState.activeTasks, key = { it.activeTaskId }) { task ->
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

                HomeTab.Reward -> Text("No rewards yet")
                HomeTab.History -> Text("No history yet")
            }
        }

        if (taskShowBottomSheet) {
            TaskBottomSheet(
                onDismissRequest = {
                    taskShowBottomSheet = false
                    homeScreenViewModel.resetNewTaskForm()
                },
                sheetState = taskSheetState,
                name = uiState.newTaskName,
                onNameChange = homeScreenViewModel::onNewTaskNameChange,
                nameError = uiState.newTaskNameError,
                coinReward = uiState.newTaskCoinReward,
                onCoinRewardChange = homeScreenViewModel::onNewTaskCoinRewardChange,
                coinError = uiState.newTaskCoinRewardError,
                onSubmit = {
                    if (homeScreenViewModel.onSubmit()) taskShowBottomSheet = false
                },
            )
        }
    }
}

@Composable
private fun AddTaskDiamondButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .size(48.dp)
            .rotate(45f)
            .semantics { role = Role.Button },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add new task",
                modifier = Modifier.rotate(-45f),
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
            Text(task.name, modifier = Modifier.weight(1f))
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
