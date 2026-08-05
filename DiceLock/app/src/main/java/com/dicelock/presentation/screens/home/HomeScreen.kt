package com.dicelock.presentation.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dicelock.presentation.components.GlassCard
import com.dicelock.presentation.components.GradientBackground
import com.dicelock.presentation.components.ProgressRing
import com.dicelock.presentation.components.SectionHeader
import com.dicelock.presentation.components.StatBadge
import com.dicelock.presentation.viewmodel.HomeViewModel
import com.dicelock.util.TimeFormatter

@Composable
fun HomeScreen(
    onOpenStatistics: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenChallenge: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val dashboard by viewModel.dashboard.collectAsStateWithLifecycle()

    GradientBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SectionHeader(title = "DiceLock", subtitle = "Today's dashboard")
                    Row {
                        IconButton(onClick = onOpenChallenge) {
                            Icon(Icons.Default.SportsEsports, contentDescription = "Challenge")
                        }
                        IconButton(onClick = onOpenStatistics) {
                            Icon(Icons.Default.ShowChart, contentDescription = "Statistics")
                        }
                        IconButton(onClick = onOpenAchievements) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = "Achievements")
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                }
            }

            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        ProgressRing(
                            progress = dashboard?.dailyProgressPercent ?: 0f,
                            label = "Daily Progress",
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatBadge("Unlocks", "${dashboard?.unlockCountToday ?: 0}")
                            StatBadge("Screen Time", TimeFormatter.formatMinutes(dashboard?.totalScreenTimeMinutes ?: 0))
                            StatBadge("Dice Winner", dashboard?.currentDiceWinner?.appName ?: "—")
                        }
                    }
                }
            }

            item {
                Text("Today's Remaining Time", style = MaterialTheme.typography.titleLarge)
            }

            items(dashboard?.appSummaries.orEmpty(), key = { it.packageName }) { summary ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(summary.appName, style = MaterialTheme.typography.titleLarge)
                            Text(
                                TimeFormatter.formatMinutes(summary.remainingMinutes) + " left",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                        Text(
                            "${summary.usedMinutes}/${summary.allocatedMinutes}m",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
