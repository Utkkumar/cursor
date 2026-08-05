package com.dicelock.presentation.screens.onboarding

import android.content.Intent
import android.os.Build
import android.provider.Settings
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dicelock.presentation.components.GlassCard
import com.dicelock.presentation.components.GradientBackground
import com.dicelock.presentation.components.SectionHeader
import com.dicelock.service.DiceLockAccessibilityService
import com.dicelock.util.PermissionUtils
import kotlinx.coroutines.delay

@Composable
fun PermissionsScreen(onAllGranted: () -> Unit) {
    val context = LocalContext.current
    var accessibilityGranted by remember { mutableStateOf(false) }
    var usageGranted by remember { mutableStateOf(false) }
    var overlayGranted by remember { mutableStateOf(false) }
    var notificationGranted by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            accessibilityGranted = PermissionUtils.isAccessibilityEnabled(context, DiceLockAccessibilityService::class.java)
            usageGranted = PermissionUtils.hasUsageAccess(context)
            overlayGranted = PermissionUtils.canDrawOverlays(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationGranted = PermissionUtils.hasNotificationPermission(context)
            }
            if (accessibilityGranted && usageGranted && overlayGranted && notificationGranted) {
                onAllGranted()
                break
            }
            delay(500)
        }
    }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(
                title = "Permissions Required",
                subtitle = "DiceLock needs these permissions to intercept and manage controlled apps.",
            )
            PermissionRow(
                title = "Accessibility",
                description = "Detect when a controlled app opens.",
                granted = accessibilityGranted,
                onRequest = { context.startActivity(PermissionUtils.accessibilityIntent(context)) },
            )
            PermissionRow(
                title = "Usage Access",
                description = "Track screen time accurately.",
                granted = usageGranted,
                onRequest = { context.startActivity(PermissionUtils.usageAccessIntent()) },
            )
            PermissionRow(
                title = "Overlay",
                description = "Show time-up and lock screens.",
                granted = overlayGranted,
                onRequest = { context.startActivity(PermissionUtils.overlayIntent(context)) },
            )
            PermissionRow(
                title = "Notifications",
                description = "Morning and evening wellness reminders.",
                granted = notificationGranted,
                onRequest = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        PermissionUtils.requestNotificationPermission(context as android.app.Activity)
                    }
                },
            )
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    description: String,
    granted: Boolean,
    onRequest: () -> Unit,
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title)
            Text(text = description)
            Text(text = if (granted) "Granted ✓" else "Required")
            if (!granted) {
                OutlinedButton(onClick = onRequest, modifier = Modifier.fillMaxWidth()) {
                    Text("Grant $title")
                }
            }
        }
    }
}
