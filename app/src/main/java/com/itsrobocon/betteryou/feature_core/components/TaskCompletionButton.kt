package com.itsrobocon.betteryou.feature_core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.itsrobocon.betteryou.feature_core.theme.HoneyGoldCTA

@Composable
fun TaskCompletionButton(
    isDone: Boolean,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    completedTint: Color = HoneyGoldCTA
) {
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isDone) 1.15f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "checkScale"
    )

    // Smooth color transition
    val iconColor by animateColorAsState(
        targetValue = if (isDone) completedTint else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "checkColor"
    )

    IconButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggleComplete()
        },
        enabled = enabled,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isDone) {
                Icons.Filled.CheckCircle
            } else {
                Icons.Outlined.RadioButtonUnchecked
            },
            contentDescription = if (isDone) "Task completed" else "Mark task as complete",
            tint = iconColor,
            modifier = Modifier
                .size(28.dp)
                .scale(scale)
        )
    }
}