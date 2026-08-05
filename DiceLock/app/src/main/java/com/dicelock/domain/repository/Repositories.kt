package com.dicelock.domain.repository

import com.dicelock.domain.model.Achievement
import com.dicelock.domain.model.ControlledApp
import com.dicelock.domain.model.DiceRollResult
import com.dicelock.domain.model.HomeDashboard
import com.dicelock.domain.model.InstalledAppInfo
import com.dicelock.domain.model.LifetimeStats
import com.dicelock.domain.model.StatisticsReport
import com.dicelock.domain.model.UnlockHistoryEntry
import com.dicelock.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun observeControlledApps(): Flow<List<ControlledApp>>
    fun observeEnabledApps(): Flow<List<ControlledApp>>
    suspend fun getControlledApp(packageName: String): ControlledApp?
    suspend fun saveSelectedApps(apps: List<InstalledAppInfo>)
    suspend fun updateDailyAllocations(allocations: Map<String, Int>)
    suspend fun consumeMinutes(packageName: String, minutes: Int)
    suspend fun resetDailyData()
    suspend fun getInstalledLaunchableApps(): List<InstalledAppInfo>
}

interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun updateSettings(transform: (UserSettings) -> UserSettings)
    suspend fun completeOnboarding()
    suspend fun completeSetup()
}

interface DiceRepository {
    suspend fun rollForApp(requestedPackage: String, allowRollAgain: Boolean): DiceRollResult
    suspend fun recordUnlock(result: DiceRollResult)
    fun observeRecentUnlocks(limit: Int = 20): Flow<List<UnlockHistoryEntry>>
}

interface DashboardRepository {
    fun observeDashboard(): Flow<HomeDashboard>
    suspend fun incrementUnlockCount()
}

interface StatisticsRepository {
    suspend fun getDailyReport(): StatisticsReport
    suspend fun getWeeklyReport(): StatisticsReport
    suspend fun getMonthlyReport(): StatisticsReport
    fun observeLifetimeStats(): Flow<LifetimeStats>
}

interface AchievementRepository {
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun evaluateAndUnlock()
    suspend fun seedDefaults()
}

interface SessionRepository {
    suspend fun onAppForeground(packageName: String)
    suspend fun onAppBackground()
    suspend fun isTimeUp(packageName: String): Boolean
}
