package com.dicelock.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dicelock.presentation.screens.achievements.AchievementsScreen
import com.dicelock.presentation.screens.challenge.ChallengeScreen
import com.dicelock.presentation.screens.dice.DiceRollScreen
import com.dicelock.presentation.screens.home.HomeScreen
import com.dicelock.presentation.screens.onboarding.OnboardingScreen
import com.dicelock.presentation.screens.onboarding.PermissionsScreen
import com.dicelock.presentation.screens.settings.SettingsScreen
import com.dicelock.presentation.screens.setup.AllocationScreen
import com.dicelock.presentation.screens.setup.AppSelectionScreen
import com.dicelock.presentation.screens.setup.DiceAssignmentScreen
import com.dicelock.presentation.screens.statistics.StatisticsScreen
import com.dicelock.presentation.screens.overlay.TimeUpScreen
import com.dicelock.presentation.viewmodel.RootViewModel

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val PERMISSIONS = "permissions"
    const val APP_SELECTION = "app_selection"
    const val DICE_ASSIGNMENT = "dice_assignment"
    const val ALLOCATION = "allocation"
    const val HOME = "home"
    const val DICE_ROLL = "dice_roll"
    const val TIME_UP = "time_up"
    const val STATISTICS = "statistics"
    const val ACHIEVEMENTS = "achievements"
    const val SETTINGS = "settings"
    const val CHALLENGE = "challenge"
}

@Composable
fun DiceLockNavHost(
    startRoute: String?,
    blockedPackage: String?,
    onLaunchApp: (String) -> Unit,
    onDismissOverlay: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    rootViewModel: RootViewModel = hiltViewModel(),
) {
    val settings by rootViewModel.settings.collectAsStateWithLifecycle()

    val initialDestination = when {
        startRoute == Routes.DICE_ROLL && blockedPackage != null -> Routes.DICE_ROLL
        startRoute == Routes.TIME_UP -> Routes.TIME_UP
        !settings.onboardingCompleted -> Routes.ONBOARDING
        !settings.setupCompleted -> Routes.APP_SELECTION
        else -> Routes.HOME
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination,
        modifier = modifier,
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onContinue = { navController.navigate(Routes.PERMISSIONS) },
            )
        }
        composable(Routes.PERMISSIONS) {
            PermissionsScreen(
                onAllGranted = {
                    rootViewModel.completeOnboarding()
                    navController.navigate(Routes.APP_SELECTION) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.APP_SELECTION) {
            AppSelectionScreen(
                onContinue = { navController.navigate(Routes.DICE_ASSIGNMENT) },
            )
        }
        composable(Routes.DICE_ASSIGNMENT) {
            DiceAssignmentScreen(
                onContinue = { navController.navigate(Routes.ALLOCATION) },
            )
        }
        composable(Routes.ALLOCATION) {
            AllocationScreen(
                onComplete = {
                    rootViewModel.completeSetup()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.APP_SELECTION) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onOpenStatistics = { navController.navigate(Routes.STATISTICS) },
                onOpenAchievements = { navController.navigate(Routes.ACHIEVEMENTS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenChallenge = { navController.navigate(Routes.CHALLENGE) },
            )
        }
        composable(Routes.DICE_ROLL) {
            DiceRollScreen(
                requestedPackage = blockedPackage.orEmpty(),
                onLaunchApp = onLaunchApp,
                onExit = onDismissOverlay,
            )
        }
        composable(Routes.TIME_UP) {
            TimeUpScreen(onReturnHome = {
                onDismissOverlay()
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.HOME) { inclusive = true }
                }
            })
        }
        composable(Routes.STATISTICS) {
            StatisticsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.ACHIEVEMENTS) {
            AchievementsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CHALLENGE) {
            ChallengeScreen(
                onBack = { navController.popBackStack() },
                onEarnedRoll = { navController.popBackStack() },
            )
        }
    }
}
