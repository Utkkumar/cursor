package com.dicelock.data.repository

import com.dicelock.data.local.dao.ControlledAppDao
import com.dicelock.data.local.dao.DailyUsageDao
import com.dicelock.data.local.dao.UnlockHistoryDao
import com.dicelock.data.local.datastore.SettingsDataStore
import com.dicelock.data.local.db.DailyUsageEntity
import com.dicelock.data.mapper.toDomain
import com.dicelock.domain.model.AppTimeSummary
import com.dicelock.domain.model.HomeDashboard
import com.dicelock.domain.repository.DashboardRepository
import com.dicelock.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val controlledAppDao: ControlledAppDao,
    private val unlockHistoryDao: UnlockHistoryDao,
    private val dailyUsageDao: DailyUsageDao,
    private val settingsDataStore: SettingsDataStore,
) : DashboardRepository {

    override fun observeDashboard(): Flow<HomeDashboard> {
        val appsFlow = controlledAppDao.observeEnabled().map { apps ->
            apps.map { entity ->
                AppTimeSummary(
                    packageName = entity.packageName,
                    appName = entity.appName,
                    remainingMinutes = entity.remainingMinutes,
                    allocatedMinutes = entity.dailyAllocationMinutes,
                    usedMinutes = entity.usedMinutesToday,
                )
            }
        }

        val unlocksFlow = unlockHistoryDao.observeRecent(50)

        return combine(appsFlow, unlocksFlow) { summaries, recentUnlocks ->
            val totalUsed = summaries.sumOf { it.usedMinutes }
            val totalAllocated = summaries.sumOf { it.allocatedMinutes }.coerceAtLeast(1)
            val progress = (totalUsed.toFloat() / totalAllocated.toFloat()).coerceIn(0f, 1f)
            val startOfDay = DateUtils.startOfTodayMillis()
            val unlockCountToday = recentUnlocks.count { it.timestamp >= startOfDay }
            val lastSelectedPackage = recentUnlocks.firstOrNull()?.selectedPackage
            val winner = summaries.firstOrNull { it.packageName == lastSelectedPackage }?.let { summary ->
                com.dicelock.domain.model.ControlledApp(
                    packageName = summary.packageName,
                    appName = summary.appName,
                    diceGroupIndex = 0,
                    diceNumber = 0,
                    dailyAllocationMinutes = summary.allocatedMinutes,
                    remainingMinutes = summary.remainingMinutes,
                    usedMinutesToday = summary.usedMinutes,
                    isEnabled = true,
                )
            }
            HomeDashboard(
                appSummaries = summaries,
                totalScreenTimeMinutes = totalUsed,
                dailyProgressPercent = progress,
                unlockCountToday = unlockCountToday,
                currentDiceWinner = winner,
            )
        }
    }

    override suspend fun incrementUnlockCount() {
        val today = DateUtils.today()
        val existing = dailyUsageDao.getByDate(today)
        dailyUsageDao.upsert(
            DailyUsageEntity(
                date = today,
                totalScreenTimeMinutes = existing?.totalScreenTimeMinutes ?: 0,
                unlockCount = (existing?.unlockCount ?: 0) + 1,
                hoursSaved = existing?.hoursSaved ?: 0f,
            ),
        )
    }
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
) : com.dicelock.domain.repository.SettingsRepository {
    override val settings = settingsDataStore.settings

    override suspend fun updateSettings(transform: (com.dicelock.domain.model.UserSettings) -> com.dicelock.domain.model.UserSettings) {
        settingsDataStore.update(transform)
    }

    override suspend fun completeOnboarding() = settingsDataStore.setOnboardingCompleted()

    override suspend fun completeSetup() = settingsDataStore.setSetupCompleted()
}
