package com.dicelock.presentation.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dicelock.presentation.components.GlassCard
import com.dicelock.presentation.components.GradientBackground
import com.dicelock.presentation.components.SectionHeader
import com.dicelock.presentation.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                SectionHeader(title = "Settings", subtitle = "Personalize DiceLock")
            }

            SettingToggle("Dark Mode", settings.darkMode) { viewModel.update { it.copy(darkMode = !it.darkMode) } }
            SettingToggle("Material You", settings.useMaterialYou) { viewModel.update { it.copy(useMaterialYou = !it.useMaterialYou) } }
            SettingToggle("Smart Mode", settings.smartModeEnabled) { viewModel.update { it.copy(smartModeEnabled = !it.smartModeEnabled) } }
            SettingToggle("Sound", settings.soundEnabled) { viewModel.update { it.copy(soundEnabled = !it.soundEnabled) } }
            SettingToggle("Vibration", settings.vibrationEnabled) { viewModel.update { it.copy(vibrationEnabled = !it.vibrationEnabled) } }
            SettingToggle("Daily Reminder", settings.dailyReminderEnabled) { viewModel.update { it.copy(dailyReminderEnabled = !it.dailyReminderEnabled) } }
            SettingToggle("Challenge Mode", settings.challengeModeEnabled) { viewModel.update { it.copy(challengeModeEnabled = !it.challengeModeEnabled) } }
            SettingToggle("Premium (demo)", settings.premiumEnabled) { viewModel.update { it.copy(premiumEnabled = !it.premiumEnabled) } }

            GlassCard {
                Column {
                    Text("Animation Speed", style = MaterialTheme.typography.titleLarge)
                    Slider(
                        value = settings.animationSpeed,
                        onValueChange = { speed -> viewModel.update { it.copy(animationSpeed = speed) } },
                        valueRange = 0.5f..2f,
                    )
                }
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Premium Features", style = MaterialTheme.typography.titleLarge)
                    Text("• Roll Again once/day")
                    Text("• Custom dice themes")
                    Text("• Cloud sync & multiple profiles")
                    Text("• AI productivity insights")
                }
            }
        }
    }
}

@Composable
private fun SettingToggle(title: String, checked: Boolean, onToggle: () -> Unit) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Switch(checked = checked, onCheckedChange = { onToggle() })
        }
    }
}
