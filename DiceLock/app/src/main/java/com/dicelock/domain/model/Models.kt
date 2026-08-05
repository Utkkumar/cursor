package com.dicelock.domain.model

data class ControlledApp(
    val packageName: String,
    val appName: String,
    val diceGroupIndex: Int,
    val diceNumber: Int,
    val dailyAllocationMinutes: Int,
    val remainingMinutes: Int,
    val usedMinutesToday: Int,
    val isEnabled: Boolean,
)

data class DiceGroup(
    val index: Int,
    val apps: List<ControlledApp>,
)

data class DiceRollResult(
    val requestedPackage: String,
    val selectedApp: ControlledApp,
    val diceGroupIndex: Int,
    val diceResult: Int,
    val grantedMinutes: Int,
    val isMatch: Boolean,
)

data class HomeDashboard(
    val appSummaries: List<AppTimeSummary>,
    val totalScreenTimeMinutes: Int,
    val dailyProgressPercent: Float,
    val unlockCountToday: Int,
    val currentDiceWinner: ControlledApp?,
)

data class AppTimeSummary(
    val packageName: String,
    val appName: String,
    val remainingMinutes: Int,
    val allocatedMinutes: Int,
    val usedMinutes: Int,
)

data class UnlockHistoryEntry(
    val id: Long,
    val timestamp: Long,
    val requestedPackage: String,
    val selectedPackage: String,
    val diceGroupIndex: Int,
    val diceResult: Int,
    val grantedMinutes: Int,
)

data class DailyUsageSnapshot(
    val date: String,
    val totalScreenTimeMinutes: Int,
    val unlockCount: Int,
    val hoursSaved: Float,
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val unlockedAt: Long?,
    val iconName: String,
)

data class LifetimeStats(
    val totalHoursSaved: Float,
    val longestStreak: Int,
    val currentStreak: Int,
    val totalRolls: Int,
)

data class StatisticsReport(
    val periodLabel: String,
    val mostUsedApp: String?,
    val mostSkippedApp: String?,
    val longestStreak: Int,
    val hoursSaved: Float,
    val productivityGainedHours: Float,
    val dailyUsage: List<DailyUsageSnapshot>,
)

data class UserSettings(
    val darkMode: Boolean = true,
    val useMaterialYou: Boolean = true,
    val animationSpeed: Float = 1f,
    val diceTheme: String = "classic",
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val dailyReminderEnabled: Boolean = true,
    val smartModeEnabled: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val setupCompleted: Boolean = false,
    val premiumEnabled: Boolean = false,
    val rollAgainUsedToday: Boolean = false,
    val challengeModeEnabled: Boolean = false,
)

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
)

data class ChallengeTask(
    val id: String,
    val title: String,
    val description: String,
    val type: ChallengeType,
    val targetValue: Int,
    val durationSeconds: Int,
)

enum class ChallengeType {
    STEPS,
    MATH,
    QUOTE,
    BREATHING,
    PUSHUPS,
}

data class ActiveSession(
    val packageName: String,
    val startedAtMillis: Long,
    val remainingMinutes: Int,
)
