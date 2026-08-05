package com.dicelock.presentation.screens.dice

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dicelock.presentation.components.ConfettiBanner
import com.dicelock.presentation.components.DiceFace
import com.dicelock.presentation.components.GlassCard
import com.dicelock.presentation.components.GradientBackground
import com.dicelock.presentation.viewmodel.DicePhase
import com.dicelock.presentation.viewmodel.DiceRollViewModel
import com.dicelock.util.TimeFormatter

@Composable
fun DiceRollScreen(
    requestedPackage: String,
    onLaunchApp: (String) -> Unit,
    onExit: () -> Unit,
    viewModel: DiceRollViewModel = hiltViewModel(),
) {
    val phase by viewModel.phase.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val view = LocalView.current

    LaunchedEffect(requestedPackage) {
        if (requestedPackage.isNotBlank()) {
            viewModel.roll(requestedPackage)
        }
    }

    LaunchedEffect(phase) {
        if (phase == DicePhase.WIN && settings.vibrationEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        }
    }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when (phase) {
                DicePhase.ROLLING -> {
                    Text("Rolling…", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(24.dp))
                    DiceFace(value = 6, rolling = true)
                }
                DicePhase.WIN -> {
                    ConfettiBanner("🎉 Your app today is")
                    Spacer(modifier = Modifier.height(16.dp))
                    GlassCard {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(result?.selectedApp?.appName.orEmpty(), style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "You now have ${TimeFormatter.formatMinutes(result?.grantedMinutes ?: 0)}",
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { result?.selectedApp?.packageName?.let(onLaunchApp) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Tap Start")
                    }
                }
                DicePhase.MISMATCH -> {
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Sorry!", style = MaterialTheme.typography.headlineMedium)
                            Text("Today's roll selected ${result?.selectedApp?.appName}.")
                            Text("Would you like to use ${result?.selectedApp?.appName} instead?")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { result?.selectedApp?.packageName?.let(onLaunchApp) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Open ${result?.selectedApp?.appName ?: "App"}")
                    }
                    if (settings.premiumEnabled && !settings.rollAgainUsedToday) {
                        OutlinedButton(
                            onClick = { viewModel.rollAgain(requestedPackage) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Roll Again")
                        }
                    }
                    OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
                        Text("Exit")
                    }
                }
            }
        }
    }
}
