package com.itsrobocon.betteryou.feature_home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA
import com.itsrobocon.betteryou.feature_habits.ui.HabitsTab
import com.itsrobocon.betteryou.feature_reward.ui.RewardTab
import com.itsrobocon.betteryou.feature_todo.ui.ToDoTab
import org.koin.androidx.compose.koinViewModel

// Habit = entity Task (template); Task = entity ActiveTask (today's occurrence).
enum class HomeTab(val label: String, val icon: ImageVector, val addDescription: String) {
    Habits("Habits", Icons.Default.Repeat, "Add habit"),
    Task("Task", Icons.Default.Today, "Add task for today"),
    Reward("Reward", Icons.Default.CardGiftcard, "Add reward"),
    ToDo("To Do", Icons.Default.Checklist, "Add to-do"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeScreenViewModel: HomeScreenViewModel = koinViewModel(),
) {
    val uiState by homeScreenViewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Task) }
    // The tab whose add sheet is open; null when none.
    var addSheetFor by remember { mutableStateOf<HomeTab?>(null) }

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
        bottomBar = {
            NavigationBar {
                HomeTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { addSheetFor = selectedTab }) {
                Icon(Icons.Default.Add, contentDescription = selectedTab.addDescription)
            }
        },
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val showAddSheet = addSheetFor == selectedTab
            val onDismissAddSheet = { addSheetFor = null }
            when (selectedTab) {
                HomeTab.Habits -> HabitsTab(showAddSheet, onDismissAddSheet)
                HomeTab.Task -> TaskTab(
                    activeTasks = uiState.activeTasks,
                    habits = uiState.tasks,
                    showAddSheet = showAddSheet,
                    onDismissAddSheet = onDismissAddSheet,
                    onAddActiveTask = homeScreenViewModel::onAddActiveTask,
                    onToggleComplete = homeScreenViewModel::toggleComplete,
                    onRemoveActiveTask = homeScreenViewModel::removeActiveTask,
                    onRemoveHabit = homeScreenViewModel::removeHabit,
                    undoableIds = uiState.undoableIds,
                    messages = homeScreenViewModel.messages,
                )
                HomeTab.Reward -> RewardTab(showAddSheet, onDismissAddSheet)
                HomeTab.ToDo -> ToDoTab(showAddSheet, onDismissAddSheet)
            }
        }
    }
}
