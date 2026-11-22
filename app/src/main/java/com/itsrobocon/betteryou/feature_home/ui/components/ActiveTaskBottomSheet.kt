package com.itsrobocon.betteryou.feature_home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.itsrobocon.betteryou.feature_core.components.PrimaryButton
import com.itsrobocon.betteryou.feature_core.components.SecondaryButton
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA
import com.itsrobocon.betteryou.feature_home.ui.HomeTaskUi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveTaskBottomSheet(
    onDismissRequest: () -> Unit,
    onNewTypeClick: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    tasks: List<Task> = emptyList(),
    onAddClick: (id: Long) -> Unit = {}
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
                .padding(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Add to today's tasks")
                PrimaryButton(
                    text = "+ New Type",
                    onClick = onNewTypeClick,
                    modifier = Modifier.width(128.dp)
                )
            }
            LazyColumn (
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                items(tasks) { task ->
                    ActivateTaskItem(
                        modifier = Modifier.fillMaxWidth(),
                        task = task,
                        onAddClick = {
                            onAddClick(task.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ActivateTaskItem(
    modifier: Modifier = Modifier,
    task: Task = Task(),
    onAddClick: () -> Unit = {}
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(task.name)
        Row (
            verticalAlignment = Alignment.CenterVertically,
        ){
            Text("(+")
            Icon(
                imageVector = Icons.Default.MonetizationOn,
                tint = HoneyGoldCTA,
                contentDescription = "coin worth",
                modifier = Modifier.size(18.dp)
            )
            Text("${task.coinReward})")
            Spacer(Modifier.size(8.dp))
            SecondaryButton(
                text = "Add",
                onClick = onAddClick,
                modifier = Modifier.width(80.dp)
                    .height(34.dp),
            )
        }
    }
}
