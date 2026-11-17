package com.itsrobocon.betteryou.feature_setup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itsrobocon.betteryou.feature_core.components.BetterYouTextField
import com.itsrobocon.betteryou.feature_core.components.PrimaryButton
import org.koin.androidx.compose.koinViewModel

@Composable
fun SetupScreen(
    modifier: Modifier = Modifier,
    setupScreenViewModel: SetupScreenViewModel = koinViewModel(),
    onNavigateToHome: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        val username = setupScreenViewModel.username.collectAsStateWithLifecycle()
        Text(
            text = "Welcome! Earn coins, claim rewards, and level up your daily routine to craft a better you.",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        // username
        BetterYouTextField(
            value = username.value,
            onValueChange = setupScreenViewModel::onUsernameChange,
            modifier = Modifier.padding(vertical = 16.dp),
            label = "What's your name?"
        )

        PrimaryButton(
            text = "Next",
            onClick = {
                setupScreenViewModel.saveUserName()
                onNavigateToHome()
            }
        )
    }
}