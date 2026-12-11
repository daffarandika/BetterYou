package com.itsrobocon.betteryou.feature_habits.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itsrobocon.betteryou.feature_core.components.HoldToRemove
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_home.ui.components.TaskBottomSheet
import org.koin.androidx.compose.koinViewModel

// Habit = entity Task (template).
@Composable
fun HabitsTab(
    showAddSheet: Boolean,
    onDismissAddSheet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HabitsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HabitList(habits = state.habits, onRemove = viewModel::remove, modifier = modifier.fillMaxSize())

    if (showAddSheet) {
        TaskBottomSheet(
            onDismissRequest = {
                viewModel.resetForm()
                onDismissAddSheet()
            },
            name = state.name,
            description = state.description,
            coinReward = state.coinReward,
            onNameChange = viewModel::onNameChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onCoinRewardChange = viewModel::onCoinRewardChange,
            nameError = state.nameError,
            descriptionError = state.descriptionError,
            coinError = state.coinRewardError,
            onSubmit = { if (viewModel.onSubmit()) onDismissAddSheet() },
        )
    }
}

@Composable
private fun HabitList(habits: List<Task>, onRemove: (Task) -> Unit, modifier: Modifier = Modifier) {
    if (habits.isEmpty()) {
        Box(contentAlignment = Alignment.Center, modifier = modifier) {
            Text("No habits yet")
        }
        return
    }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(habits, key = { it.id }) { habit ->
            HoldToRemove(name = habit.name, onRemove = { onRemove(habit) }) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(16.dp),
                    ) {
                        Text(habit.name, modifier = Modifier.weight(1f))
                        Text("+${habit.coinReward} coin")
                    }
                }
            }
        }
    }
}
