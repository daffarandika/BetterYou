package com.itsrobocon.betteryou.feature_todo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itsrobocon.betteryou.feature_core.components.HoldToRemove
import com.itsrobocon.betteryou.feature_core.components.TaskCompletionButton
import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA
import org.koin.androidx.compose.koinViewModel

/** Persistent to-do list. The FAB opens the add sheet via [showAddSheet]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToDoTab(
    showAddSheet: Boolean,
    onDismissAddSheet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ToDoViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (state.todos.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("No to-dos yet")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(state.todos, key = { it.id }) { todo ->
                    HoldToRemove(name = todo.title, onRemove = { viewModel.remove(todo) }) {
                        ToDoItem(
                            todo = todo,
                            // A done to-do is locked once its 5s undo window has passed.
                            canToggle = !todo.done || todo.id in state.undoableIds,
                            onToggleComplete = { viewModel.toggleComplete(todo) },
                            modifier = Modifier.fillMaxWidth(),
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
        ToDoBottomSheet(
            onDismissRequest = {
                viewModel.resetForm()
                onDismissAddSheet()
            },
            title = state.title,
            coinReward = state.coinReward,
            onTitleChange = viewModel::onTitleChange,
            onCoinRewardChange = viewModel::onCoinRewardChange,
            titleError = state.titleError,
            coinError = state.coinRewardError,
            onSubmit = { if (viewModel.onSubmit()) onDismissAddSheet() },
        )
    }
}

@Composable
private fun ToDoItem(
    todo: ToDo,
    canToggle: Boolean,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(todo.title, modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (todo.coinReward > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clearAndSetSemantics { contentDescription = "+${todo.coinReward} coins" },
                    ) {
                        Text("(+")
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            tint = HoneyGoldCTA,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("${todo.coinReward})")
                    }
                    Spacer(Modifier.size(8.dp))
                }
                TaskCompletionButton(
                    isDone = todo.done,
                    enabled = canToggle,
                    onToggleComplete = onToggleComplete,
                )
            }
        }
    }
}
