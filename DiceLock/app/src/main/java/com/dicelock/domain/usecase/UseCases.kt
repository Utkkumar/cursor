package com.dicelock.domain.usecase

import com.dicelock.domain.model.DiceRollResult
import com.dicelock.domain.model.HomeDashboard
import com.dicelock.domain.model.InstalledAppInfo
import com.dicelock.domain.model.StatisticsReport
import com.dicelock.domain.model.UserSettings
import com.dicelock.domain.repository.AchievementRepository
import com.dicelock.domain.repository.AppRepository
import com.dicelock.domain.repository.DashboardRepository
import com.dicelock.domain.repository.DiceRepository
import com.dicelock.domain.repository.SettingsRepository
import com.dicelock.domain.repository.StatisticsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDashboardUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
) {
    operator fun invoke(): Flow<HomeDashboard> = dashboardRepository.observeDashboard()
}

class GetInstalledAppsUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    suspend operator fun invoke(): List<InstalledAppInfo> = appRepository.getInstalledLaunchableApps()
}

class SaveSelectedAppsUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    suspend operator fun invoke(apps: List<InstalledAppInfo>) = appRepository.saveSelectedApps(apps)
}

class UpdateDailyAllocationsUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    suspend operator fun invoke(allocations: Map<String, Int>) =
        appRepository.updateDailyAllocations(allocations)
}

class RollDiceUseCase @Inject constructor(
    private val diceRepository: DiceRepository,
    private val dashboardRepository: DashboardRepository,
    private val achievementRepository: AchievementRepository,
) {
    suspend operator fun invoke(requestedPackage: String, allowRollAgain: Boolean = false): DiceRollResult {
        val result = diceRepository.rollForApp(requestedPackage, allowRollAgain)
        diceRepository.recordUnlock(result)
        dashboardRepository.incrementUnlockCount()
        achievementRepository.evaluateAndUnlock()
        return result
    }
}

class ObserveSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<UserSettings> = settingsRepository.settings
}

class CompleteOnboardingUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke() = settingsRepository.completeOnboarding()
}

class CompleteSetupUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val achievementRepository: AchievementRepository,
) {
    suspend operator fun invoke() {
        settingsRepository.completeSetup()
        achievementRepository.seedDefaults()
    }
}

class GetStatisticsUseCase @Inject constructor(
    private val statisticsRepository: StatisticsRepository,
) {
    suspend fun daily(): StatisticsReport = statisticsRepository.getDailyReport()
    suspend fun weekly(): StatisticsReport = statisticsRepository.getWeeklyReport()
    suspend fun monthly(): StatisticsReport = statisticsRepository.getMonthlyReport()
}

class UpdateSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(transform: (UserSettings) -> UserSettings) =
        settingsRepository.updateSettings(transform)
}

class ObserveControlledAppsUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    operator fun invoke() = appRepository.observeControlledApps()
}

class ResetDailyDataUseCase @Inject constructor(
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke() {
        appRepository.resetDailyData()
        settingsRepository.updateSettings { it.copy(rollAgainUsedToday = false) }
    }
}
