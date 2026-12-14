package com.itsrobocon.betteryou.feature_home.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itsrobocon.betteryou.feature_core.components.SecondaryButton
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA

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
        Text(task.name, modifier = Modifier.weight(1f))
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
                modifier = Modifier.width(80.dp),
            )
        }
    }
}
