package com.dicelock

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dicelock.presentation.navigation.DiceLockNavHost
import com.dicelock.presentation.theme.DiceLockTheme
import com.dicelock.service.DiceLockAccessibilityService
import com.dicelock.service.OverlayController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var overlayController: OverlayController

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val startRoute = intent.getStringExtra(EXTRA_START_ROUTE)
        val requestedPackage = intent.getStringExtra(EXTRA_REQUESTED_PACKAGE)

        setContent {
            val blockedPackage by DiceLockAccessibilityService.blockedPackage.collectAsStateWithLifecycle(
                initialValue = requestedPackage,
            )

            DiceLockTheme {
                DiceLockNavHost(
                    startRoute = startRoute,
                    blockedPackage = blockedPackage ?: requestedPackage,
                    onLaunchApp = { packageName ->
                        overlayController.launchControlledApp(packageName)
                    },
                    onDismissOverlay = {
                        DiceLockAccessibilityService.clearBlockedPackage()
                        overlayController.hideTimeUpOverlay()
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        recreate()
    }

    companion object {
        const val EXTRA_START_ROUTE = "start_route"
        const val EXTRA_REQUESTED_PACKAGE = "requested_package"
        const val ROUTE_DICE_ROLL = "dice_roll"
        const val ROUTE_TIME_UP = "time_up"
        const val ROUTE_HOME = "home"
    }
}
