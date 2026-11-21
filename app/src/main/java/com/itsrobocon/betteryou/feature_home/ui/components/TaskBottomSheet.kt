package com.itsrobocon.betteryou.feature_home.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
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
fun TaskBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    name: String = "",
    description: String = "",
    coinReward: String = "",
    onNameChange: (String) -> Unit = {},
    onDescriptionChange: (String) -> Unit = {},
    onCoinRewardChange: (String) -> Unit = {},
    nameError: String? = null,
    descriptionError: String? = null,
    coinError: String? = null,
    onSubmit: () -> Unit = {}
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(12.dp)
        ) {
            Text(
                text = "Insert new task",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.size(8.dp))

            BetterYouTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = "Name",
                errorMessage = nameError
            )
            Spacer(Modifier.size(8.dp))

            BetterYouTextField(
                value = description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = "Description",
                singleLine = false,
                maxLines = 3,
                errorMessage = descriptionError
            )
            Spacer(Modifier.size(8.dp))

            BetterYouTextField(
                value = coinReward,
                onValueChange = onCoinRewardChange,
                modifier = Modifier.fillMaxWidth(),
                label = "Coin Amount",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                errorMessage = coinError
            )
            Spacer(Modifier.size(16.dp))

            PrimaryButton(
                text = "Save",
                onClick = onSubmit
            )
        }
    }
}
