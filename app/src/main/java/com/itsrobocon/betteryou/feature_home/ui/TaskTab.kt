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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.itsrobocon.betteryou.feature_core.components.HoldToRemove
import com.itsrobocon.betteryou.feature_core.components.TaskCompletionButton
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA
import com.itsrobocon.betteryou.feature_home.ui.components.ActiveTaskBottomSheet
import kotlinx.coroutines.flow.Flow

/** Today's tasks (ActiveTask). The FAB opens the habit picker via [showAddSheet]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTab(
    activeTasks: List<HomeTaskUi>,
    habits: List<Task>,
    showAddSheet: Boolean,
    onDismissAddSheet: () -> Unit,
    onAddActiveTask: (habitId: Long) -> Unit,
    onToggleComplete: (HomeTaskUi, Boolean) -> Unit,
    onRemoveActiveTask: (HomeTaskUi) -> Unit,
    onRemoveHabit: (Task) -> Unit,
    undoableIds: Set<Long>,
    messages: Flow<String>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(messages) {
        messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (activeTasks.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("No tasks yet")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(activeTasks, key = { it.activeTaskId }) { task ->
                    HoldToRemove(name = task.name, onRemove = { onRemoveActiveTask(task) }) {
                        ActiveTaskItem(
                            task = task,
                            // A done task is locked once its 5s undo window has passed.
                            canToggle = !task.done || task.activeTaskId in undoableIds,
                            modifier = Modifier.fillMaxWidth(),
                            toggleComplete = { isDone -> onToggleComplete(task, isDone) },
                        )
                    }
                }
            }
        }
        // Bottom padding keeps the snackbar clear of the FAB.
        SnackbarHost(
            snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
        )
    }

    if (showAddSheet) {
        ActiveTaskBottomSheet(
            onDismissRequest = onDismissAddSheet,
            habits = habits,
            onAddClick = onAddActiveTask,
            onRemove = onRemoveHabit,
        )
    }
}

@Composable
fun ActiveTaskItem(
    modifier: Modifier = Modifier,
    task: HomeTaskUi = HomeTaskUi(),
    canToggle: Boolean = true,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clearAndSetSemantics { contentDescription = "+${task.coinReward} coins" },
                ) {
                    Text("(+")
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        tint = HoneyGoldCTA,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("${task.coinReward})")
                }
                Spacer(Modifier.size(8.dp))
                TaskCompletionButton(
                    isDone = task.done,
                    enabled = canToggle,
                    onToggleComplete = { toggleComplete(!task.done) },
                )
            }
        }
    }
}
