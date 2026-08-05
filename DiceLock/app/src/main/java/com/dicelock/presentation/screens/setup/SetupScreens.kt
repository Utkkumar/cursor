package com.dicelock.presentation.screens.setup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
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
import com.dicelock.presentation.viewmodel.AllocationViewModel
import com.dicelock.presentation.viewmodel.AppSelectionViewModel
import com.dicelock.presentation.viewmodel.DiceAssignmentViewModel
import com.dicelock.util.TimeFormatter

@Composable
fun AppSelectionScreen(
    onContinue: () -> Unit,
    viewModel: AppSelectionViewModel = hiltViewModel(),
) {
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val selected by viewModel.selected.collectAsStateWithLifecycle()

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            SectionHeader(
                title = "Step 1 · Select Apps",
                subtitle = "Choose the apps DiceLock should control.",
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(apps, key = { it.packageName }) { app ->
                    GlassCard(
                        modifier = Modifier.clickable { viewModel.toggle(app.packageName) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(app.appName, style = MaterialTheme.typography.titleLarge)
                                Text(app.packageName, style = MaterialTheme.typography.labelLarge)
                            }
                            Checkbox(
                                checked = selected.contains(app.packageName),
                                onCheckedChange = { viewModel.toggle(app.packageName) },
                            )
                        }
                    }
                }
            }
            Button(
                onClick = { viewModel.saveSelection(onContinue) },
                enabled = selected.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Continue (${selected.size} selected)")
            }
        }
    }
}

@Composable
fun DiceAssignmentScreen(
    onContinue: () -> Unit,
    viewModel: DiceAssignmentViewModel = hiltViewModel(),
) {
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val grouped = apps.groupBy { it.diceGroupIndex }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(
                title = "Step 2 · Dice Assignment",
                subtitle = "Each app gets a dice number. Extra dice are created automatically.",
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                grouped.forEach { (groupIndex, groupApps) ->
                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Dice ${groupIndex + 1}", style = MaterialTheme.typography.titleLarge)
                                groupApps.forEach { app ->
                                    Text("${app.appName} → ${app.diceNumber}")
                                }
                            }
                        }
                    }
                }
            }
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                Text("Continue")
            }
        }
    }
}

@Composable
fun AllocationScreen(
    onComplete: () -> Unit,
    viewModel: AllocationViewModel = hiltViewModel(),
) {
    val apps by viewModel.apps.collectAsStateWithLifecycle()

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(
                title = "Step 3 · Daily Time",
                subtitle = "Set daily minutes for each app. Resets at midnight.",
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AllocationRow(
                        appName = app.appName,
                        minutes = app.dailyAllocationMinutes,
                        onChange = { viewModel.setAllocation(app.packageName, it) },
                    )
                }
            }
            Button(onClick = { viewModel.save(onComplete) }, modifier = Modifier.fillMaxWidth()) {
                Text("Finish Setup")
            }
        }
    }
}

@Composable
private fun AllocationRow(
    appName: String,
    minutes: Int,
    onChange: (Int) -> Unit,
) {
    val presets = listOf(15, 20, 30, 45, 60)
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(appName, style = MaterialTheme.typography.titleLarge)
            Text(TimeFormatter.formatMinutes(minutes))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    Button(onClick = { onChange(preset) }) {
                        Text("${preset}m")
                    }
                }
            }
        }
    }
}
