package com.itsrobocon.betteryou.feature_todo.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.itsrobocon.betteryou.feature_core.components.BetterYouTextField
import com.itsrobocon.betteryou.feature_core.components.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToDoBottomSheet(
    onDismissRequest: () -> Unit,
    title: String,
    coinReward: String,
    onTitleChange: (String) -> Unit,
    onCoinRewardChange: (String) -> Unit,
    titleError: String?,
    coinError: String?,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(12.dp)
        ) {
            Text("Insert new to-do", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.size(8.dp))

            BetterYouTextField(
                value = title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = "Title",
                errorMessage = titleError,
            )
            Spacer(Modifier.size(8.dp))

            BetterYouTextField(
                value = coinReward,
                onValueChange = onCoinRewardChange,
                modifier = Modifier.fillMaxWidth(),
                label = "Coin reward (optional)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                errorMessage = coinError,
            )
            Spacer(Modifier.size(16.dp))

            PrimaryButton(text = "Save", onClick = onSubmit)
        }
    }
}
