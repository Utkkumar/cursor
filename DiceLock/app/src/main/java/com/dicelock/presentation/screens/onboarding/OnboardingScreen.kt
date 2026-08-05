package com.dicelock.presentation.screens.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dicelock.presentation.components.GlassCard
import com.dicelock.presentation.components.GradientBackground
import com.dicelock.presentation.components.SectionHeader

@Composable
fun OnboardingScreen(onContinue: () -> Unit) {
    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = "🎲", style = MaterialTheme.typography.displayLarge)
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = "Welcome to DiceLock",
                subtitle = "Instead of endlessly opening social media, DiceLock makes you earn access. Every time you want to use an app, the dice decides which app you get.",
            )
            Spacer(modifier = Modifier.height(24.dp))
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("• Gamified access to distracting apps")
                    Text("• Daily time limits that reset at midnight")
                    Text("• Smart mode to favor apps with remaining time")
                    Text("• Challenge mode to earn extra rolls")
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxSize(0.6f)) {
                Text("Get Started")
            }
        }
    }
}

@Composable
fun OnboardingPage(text: String) {
    Text(text = text, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
}
