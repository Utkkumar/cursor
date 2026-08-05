package com.dicelock.presentation.screens.challenge

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dicelock.domain.model.ChallengeTask
import com.dicelock.domain.model.ChallengeType
import com.dicelock.presentation.components.GlassCard
import com.dicelock.presentation.components.GradientBackground
import com.dicelock.presentation.components.SectionHeader
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun ChallengeScreen(
    onBack: () -> Unit,
    onEarnedRoll: () -> Unit,
) {
    val challenges = remember {
        listOf(
            ChallengeTask("steps", "Walk 500 steps", "Move around to unlock an extra roll.", ChallengeType.STEPS, 500, 0),
            ChallengeTask("math", "Quick Math", "Solve a mental math puzzle.", ChallengeType.MATH, 1, 0),
            ChallengeTask("quote", "Mindful Moment", "Read a motivational quote for 30 seconds.", ChallengeType.QUOTE, 0, 30),
            ChallengeTask("breathing", "Breathing Exercise", "Complete a 2-minute breathing exercise.", ChallengeType.BREATHING, 0, 120),
            ChallengeTask("pushups", "Motion Challenge", "Perform 10 push-ups (approximated via motion).", ChallengeType.PUSHUPS, 10, 0),
        )
    }
    var selected by remember { mutableStateOf(challenges.first()) }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            SectionHeader(
                title = "Challenge Mode",
                subtitle = "Complete a real-world task to earn one extra roll.",
            )

            challenges.forEach { challenge ->
                GlassCard {
                    Column {
                        Text(challenge.title, style = MaterialTheme.typography.titleLarge)
                        Text(challenge.description)
                        Button(onClick = { selected = challenge }) {
                            Text(if (selected.id == challenge.id) "Selected" else "Choose")
                        }
                    }
                }
            }

            when (selected.type) {
                ChallengeType.STEPS -> StepChallenge(target = selected.targetValue, onComplete = onEarnedRoll)
                ChallengeType.MATH -> MathChallenge(onComplete = onEarnedRoll)
                ChallengeType.QUOTE -> TimedQuoteChallenge(seconds = selected.durationSeconds, onComplete = onEarnedRoll)
                ChallengeType.BREATHING -> BreathingChallenge(seconds = selected.durationSeconds, onComplete = onEarnedRoll)
                ChallengeType.PUSHUPS -> PushupChallenge(target = selected.targetValue, onComplete = onEarnedRoll)
            }
        }
    }
}

@Composable
private fun StepChallenge(target: Int, onComplete: () -> Unit) {
    var steps by remember { mutableIntStateOf(0) }
    GlassCard {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Steps: $steps / $target")
            Button(onClick = { steps += 50 }) { Text("Simulate Steps (+50)") }
            if (steps >= target) {
                Button(onClick = onComplete, modifier = Modifier.fillMaxWidth()) {
                    Text("Earn Extra Roll")
                }
            }
        }
    }
}

@Composable
private fun MathChallenge(onComplete: () -> Unit) {
    val a = remember { Random.nextInt(5, 15) }
    val b = remember { Random.nextInt(5, 15) }
    var answer by remember { mutableStateOf("") }
    GlassCard {
        Column {
            Text("What is $a + $b?")
            OutlinedTextField(value = answer, onValueChange = { answer = it }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = onComplete,
                enabled = answer.toIntOrNull() == a + b,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Submit")
            }
        }
    }
}

@Composable
private fun TimedQuoteChallenge(seconds: Int, onComplete: () -> Unit) {
    var remaining by remember { mutableIntStateOf(seconds) }
    LaunchedEffect(Unit) {
        while (remaining > 0) {
            delay(1000)
            remaining--
        }
    }
    GlassCard {
        Column {
            Text("\"Small steps every day beat endless scrolling.\"")
            Spacer(modifier = Modifier.height(8.dp))
            Text("Keep reading… ${remaining}s")
            Button(onClick = onComplete, enabled = remaining == 0, modifier = Modifier.fillMaxWidth()) {
                Text("Earn Extra Roll")
            }
        }
    }
}

@Composable
private fun BreathingChallenge(seconds: Int, onComplete: () -> Unit) {
    var remaining by remember { mutableIntStateOf(seconds) }
    LaunchedEffect(Unit) {
        while (remaining > 0) {
            delay(1000)
            remaining--
        }
    }
    GlassCard {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Breathe in… breathe out…")
            Text("${remaining}s remaining")
            Button(onClick = onComplete, enabled = remaining == 0, modifier = Modifier.fillMaxWidth()) {
                Text("Complete Breathing")
            }
        }
    }
}

@Composable
private fun PushupChallenge(target: Int, onComplete: () -> Unit) {
    val context = LocalContext.current
    var reps by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(SensorManager::class.java)
        val listener = object : SensorEventListener {
            private var lastPeak = 0f
            override fun onSensorChanged(event: SensorEvent) {
                val magnitude = abs(event.values[0]) + abs(event.values[1]) + abs(event.values[2])
                if (magnitude > 25f && System.currentTimeMillis() - lastPeak > 800) {
                    lastPeak = System.currentTimeMillis().toFloat()
                    reps = (reps + 1).coerceAtMost(target)
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_NORMAL)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    GlassCard {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Detected reps: $reps / $target")
            Button(onClick = { reps = (reps + 1).coerceAtMost(target) }) { Text("Manual Rep") }
            Button(onClick = onComplete, enabled = reps >= target, modifier = Modifier.fillMaxWidth()) {
                Text("Earn Extra Roll")
            }
        }
    }
}
