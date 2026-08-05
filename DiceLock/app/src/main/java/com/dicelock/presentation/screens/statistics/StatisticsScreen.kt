package com.dicelock.presentation.screens.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dicelock.presentation.components.GlassCard
import com.dicelock.presentation.components.GradientBackground
import com.dicelock.presentation.components.SectionHeader
import com.dicelock.presentation.components.StatBadge
import com.dicelock.presentation.viewmodel.StatisticsViewModel
import com.dicelock.presentation.viewmodel.StatsPeriod

@Composable
fun StatisticsScreen(
    onBack: () -> Unit,
    viewModel: StatisticsViewModel = hiltViewModel(),
) {
    var period by remember { mutableStateOf(StatsPeriod.DAILY) }
    val report by viewModel.report.collectAsStateWithLifecycle()

    LaunchedEffect(period) { viewModel.load(period) }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                SectionHeader(title = "Statistics", subtitle = report?.periodLabel)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = period == StatsPeriod.DAILY, onClick = { period = StatsPeriod.DAILY }, label = { Text("Daily") })
                FilterChip(selected = period == StatsPeriod.WEEKLY, onClick = { period = StatsPeriod.WEEKLY }, label = { Text("Weekly") })
                FilterChip(selected = period == StatsPeriod.MONTHLY, onClick = { period = StatsPeriod.MONTHLY }, label = { Text("Monthly") })
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Most Used App", style = MaterialTheme.typography.titleLarge)
                    Text(report?.mostUsedApp ?: "—")
                    Text("Most Skipped App", style = MaterialTheme.typography.titleLarge)
                    Text(report?.mostSkippedApp ?: "—")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatBadge("Longest Streak", "${report?.longestStreak ?: 0} days")
                StatBadge("Hours Saved", String.format("%.1f", report?.hoursSaved ?: 0f))
                StatBadge("Productivity", String.format("%.1f h", report?.productivityGainedHours ?: 0f))
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Usage Trend", style = MaterialTheme.typography.titleLarge)
                    report?.dailyUsage?.forEach { day ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(day.date)
                            Text("${day.totalScreenTimeMinutes} min · ${day.unlockCount} unlocks")
                        }
                    } ?: Text("No data yet")
                }
            }
        }
    }
}
