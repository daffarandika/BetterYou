package com.itsrobocon.betteryou.feature_reward.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itsrobocon.betteryou.feature_core.components.CoinBadge
import com.itsrobocon.betteryou.feature_core.components.HoldToRemove
import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import org.koin.androidx.compose.koinViewModel

@Composable
fun RewardTab(
    showAddSheet: Boolean,
    onDismissAddSheet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RewardViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        RewardList(
            rewards = state.rewards,
            onRedeem = viewModel::redeem,
            onRemove = viewModel::remove,
            modifier = Modifier.fillMaxSize(),
        )
        // Bottom padding keeps the snackbar clear of the FAB.
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
        )
    }

    if (showAddSheet) {
        val dismiss = {
            viewModel.resetForm()
            onDismissAddSheet()
        }
        RewardBottomSheet(
            state = state,
            onDismissRequest = dismiss,
            onNameChange = viewModel::onNameChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onPriceChange = viewModel::onPriceChange,
            onSubmit = { if (viewModel.addReward()) onDismissAddSheet() },
        )
    }
}

@Composable
private fun RewardList(
    rewards: List<Reward>,
    onRedeem: (Reward) -> Unit,
    onRemove: (Reward) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (rewards.isEmpty()) {
        Box(contentAlignment = Alignment.Center, modifier = modifier) {
            Text("No rewards yet")
        }
        return
    }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(rewards, key = { it.id }) { reward ->
            HoldToRemove(name = reward.name, onRemove = { onRemove(reward) }) {
                RewardRow(reward = reward, onRedeem = { onRedeem(reward) })
            }
        }
    }
}

@Composable
private fun RewardRow(
    reward: Reward,
    onRedeem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = reward.name, style = MaterialTheme.typography.bodyLarge)
        }
        CoinBadge(coins = reward.coinPrice)
        TextButton(
            onClick = onRedeem,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics { contentDescription = "Redeem ${reward.name}" },
        ) { Text("Redeem") }
    }
}
