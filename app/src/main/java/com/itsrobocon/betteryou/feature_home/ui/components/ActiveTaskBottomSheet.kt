package com.itsrobocon.betteryou.feature_home.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itsrobocon.betteryou.feature_core.components.HoldToRemove
import com.itsrobocon.betteryou.feature_core.db.entity.Task

/** Habit picker: stays open after Add so one habit can be added to today several times. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveTaskBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    habits: List<Task> = emptyList(),
    onAddClick: (habitId: Long) -> Unit = {},
    onRemove: (Task) -> Unit = {},
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            Text("Add to today's tasks", modifier = Modifier.padding(16.dp))
            if (habits.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                ) {
                    Text("No habits yet. Create one in the Habits tab.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(habits, key = { it.id }) { habit ->
                        HoldToRemove(name = habit.name, onRemove = { onRemove(habit) }) {
                            ActivateTaskItem(
                                task = habit,
                                onAddClick = { onAddClick(habit.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
